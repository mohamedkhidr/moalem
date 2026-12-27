# Design: Splash, Onboarding, and Authentication Flow

## Context

See `proposal.md` (Why & Scope) and `specs/onboarding/spec.md`, `specs/user-auth/spec.md` for behavioral requirements.

Issue #1 established `MoallemTheme` (RTL Arabic, Dark-first `#0B1120` / Light `#F6F8FB`), `ThemePreferences` / `ThemeRepository` / `ThemeViewModel`, and `MoallemShell` with top-level routes (`ScheduleRoute`, `GroupsRoute`, `StudentsRoute`, `PaymentsRoute`, `StatisticsRoute`, `SettingsRoute`). Currently `App.kt` unconditionally renders `MoallemShell` on startup. Issue #2 wraps `MoallemShell` inside a root entry flow (`Splash` → `Onboarding` → `Auth` → `MainShell`) backed by synchronous local session persistence.

## Goals / Non-Goals

**Goals:**
- Route returning authenticated teachers straight to the Weekly Schedule Dashboard (`MainShellRoute`) on frame 1 without flashing Splash, Onboarding, or Auth.
- Present a polished RTL Arabic Splash screen for first-time and signed-out users with auto-redirect and a fallback manual CTA.
- Present a 3-step RTL Onboarding stepper (Schedule, QR Attendance, Financial Tracking) adapting cleanly across Desktop (`>= 840.dp`) and Mobile (`< 840.dp`).
- Provide a responsive RTL Login & Registration flow with phone/email + password validation, WCAG AA error tokens in both Dark and Light themes, local teacher profile persistence, and Sign Out from Settings.
- Keep validation and state transitions pure and unit-testable in `commonTest`.

**Non-Goals:**
- Integrating a remote authentication server or SMS/email OTP service (the `SessionRepository` / `AuthRepository` boundary is structured so Ktor API calls can replace local authentication later without altering ViewModels or screens).
- Storing passwords in plaintext on disk (local session stores only `is_authenticated`, `teacher_name`, `teacher_subject`, and `teacher_identifier` — never the raw password).

## Decisions

### 1. Synchronous Session Persistence (`data/preferences/SessionPreferences.kt`)
- **Decision**: Define a platform-agnostic `SessionPreferences` interface in `commonMain` alongside immutable `TeacherProfile` and `SessionState` models:
  ```kotlin
  data class TeacherProfile(
      val fullName: String,
      val subject: String,
      val identifier: String,
  ) {
      val badgeLabel: String get() = "$fullName • $subject"
  }

  data class SessionState(
      val hasCompletedOnboarding: Boolean = false,
      val isAuthenticated: Boolean = false,
      val teacherProfile: TeacherProfile? = null,
  )

  interface SessionPreferences {
      fun loadSession(): SessionState
      fun setOnboardingCompleted(completed: Boolean)
      fun saveAuthenticatedSession(profile: TeacherProfile)
      fun clearAuthenticatedSession()
  }
  ```
  Platform implementations reuse the exact same lightweight storage mechanisms established in Issue #1:
  - **Android (`androidMain`)**: `AndroidSessionPreferences(context: Context)` using `SharedPreferences("moallem_prefs")`.
  - **iOS (`iosMain`)**: `IosSessionPreferences()` using `NSUserDefaults.standardUserDefaults`.
  - **Desktop (`jvmMain`)**: `JvmSessionPreferences()` using `java.util.prefs.Preferences.userRoot().node("com/moalim/app")`.
- **Rationale**: Synchronous startup read lets `App.kt` decide immediately whether `startDestination` is `MainShellRoute` (returning authenticated user) or `SplashRoute` (first-time or signed-out user), preventing any redirect flicker.

### 2. `SessionRepository` Singleton (`data/repository/SessionRepository.kt`)
- **Decision**: Create `SessionRepository(private val sessionPreferences: SessionPreferences)` exposing `val sessionState: StateFlow<SessionState>` initialized synchronously from `sessionPreferences.loadSession()`.
  - `completeOnboarding()`: persists `hasCompletedOnboarding = true` and updates `sessionState`.
  - `login(identifier: String)`: creates/restores a `TeacherProfile` (defaulting to `أ. كريم المنصور` / `رياضيات` if no prior profile is saved for that device, or preserving the saved profile name/subject), marks onboarding completed and authenticated, and persists.
  - `register(fullName: String, subject: String, identifier: String)`: saves `TeacherProfile(fullName, subject, identifier)`, marks onboarding completed and authenticated, and persists.
  - `signOut()`: calls `clearAuthenticatedSession()`, sets `isAuthenticated = false` while keeping `hasCompletedOnboarding = true`.
- **Alternative considered**: Keeping auth state only inside `AuthViewModel` — rejected because `App.kt` (root navigation), `MoallemShell` (teacher badge), and `SettingsPlaceholderScreen` (sign-out action) all need reactive access to the same session state.

### 3. Pure Arabic Form Validation (`domain/validation/AuthValidator.kt`)
- **Decision**: Centralize all validation rules in a pure `AuthValidator` object in `commonMain`:
  - **Identifier (`phone` or `email`)**:
    - Empty → `"يرجى إدخال رقم الهاتف أو البريد الإلكتروني"`
    - Contains `@` → validate standard email pattern; if invalid → `"يرجى إدخال بريد إلكتروني صحيح"`
    - Otherwise → normalize Arabic-Indic digits (`٠-٩` → `0-9`) and strip spaces/dashes/`+`; require 10–15 digits (supporting Egyptian `01xxxxxxxxx` and international numbers); if invalid → `"يرجى إدخال رقم هاتف صحيح أو بريد إلكتروني"`
  - **Password**:
    - Empty → `"يرجى إدخال كلمة المرور"`
    - Length `< 6` → `"يجب أن تتكون كلمة المرور من 6 أحرف على الأقل"`
  - **Registration-only fields**:
    - `fullName` blank or `< 3` chars → `"يرجى إدخال الاسم الكامل (3 أحرف على الأقل)"`
    - `subject` blank → `"يرجى إدخال المادة الدراسية"`
    - `confirmPassword` != `password` → `"كلمتا المرور غير متطابقتين"`
- **Rationale**: Supporting Arabic-Indic digits (`٠١٠...`) prevents frustrating false rejections for Arabic keyboard users, and pure Kotlin functions are trivial to test thoroughly in `commonTest`.

### 4. ViewModel Contracts (`OnboardingViewModel`, `AuthViewModel`)
- **`OnboardingViewModel(private val sessionRepository: SessionRepository) : ViewModel()`**:
  ```kotlin
  data class OnboardingUiState(
      val currentStep: Int = 0,
      val totalSteps: Int = 3,
      val isCompleted: Boolean = false,
  ) {
      val isFirstStep: Boolean get() = currentStep == 0
      val isLastStep: Boolean get() = currentStep == totalSteps - 1
  }
  ```
  - Actions: `nextStep()`, `previousStep()`, `goToStep(index: Int)`, `skip()`, `complete()`.
  - `skip()` and `complete()` call `sessionRepository.completeOnboarding()` and mark `isCompleted = true`.
- **`AuthViewModel(private val sessionRepository: SessionRepository) : ViewModel()`**:
  ```kotlin
  enum class AuthMode { LOGIN, REGISTER }

  data class AuthUiState(
      val mode: AuthMode = AuthMode.LOGIN,
      val fullName: String = "",
      val subject: String = "",
      val identifier: String = "",
      val password: String = "",
      val confirmPassword: String = "",
      val isPasswordVisible: Boolean = false,
      val fullNameError: String? = null,
      val subjectError: String? = null,
      val identifierError: String? = null,
      val passwordError: String? = null,
      val confirmPasswordError: String? = null,
      val isAuthenticated: Boolean = false,
  )
  ```
  - Actions: `switchMode(mode: AuthMode)` (clears all field errors), `onFullNameChange()`, `onSubjectChange()`, `onIdentifierChange()`, `onPasswordChange()`, `onConfirmPasswordChange()`, `togglePasswordVisibility()`, `submit()`.
  - Each field setter clears its own field error immediately on edit so error states feel responsive.

### 5. Accessible Error Tokens (`ui/theme/Color.kt`, `ui/theme/Theme.kt`)
- **Decision**: Add explicit WCAG AA error color tokens to `MoallemPalette` and map them into `MoallemDarkColorScheme` and `MoallemLightColorScheme`:
  - **Dark**: `error = #F87171`, `onError = #0B1120`, `errorContainer = #450A0A`, `onErrorContainer = #FECACA`
  - **Light**: `error = #DC2626`, `onError = #FFFFFF`, `errorContainer = #FEE2E2`, `onErrorContainer = #991B1B`
- **Rationale**: Default Material 3 dark/light error colors do not match Moallem's `#0B1120` / `#F6F8FB` surfaces as cleanly; explicit tokens guarantee accessible contrast in both themes.

### 6. Root Entry Navigation & Responsive Layouts (`App.kt`, `navigation/Routes.kt`)
- **Root Routes (`@Serializable`)**:
  - `SplashRoute`
  - `OnboardingRoute`
  - `AuthRoute`
  - `MainShellRoute`
- **Startup Flow**:
  - `App.kt` observes `sessionRepository.sessionState` (via `AppSessionViewModel` or `SessionRepository` injected by Koin).
  - Compute initial `startDestination`: if `initialSession.isAuthenticated` → `MainShellRoute`; else → `SplashRoute`.
  - Inside `SplashRoute`: `LaunchedEffect(Unit)` waits `1200ms` (and exposes an immediate `"متابعة"` CTA button) then navigates with `popUpTo<SplashRoute> { inclusive = true }` to `MainShellRoute` (if authenticated), `AuthRoute` (if `hasCompletedOnboarding`), or `OnboardingRoute` (first-run).
  - Inside `OnboardingRoute`: finishing or skipping navigates to `AuthRoute` with `popUpTo<OnboardingRoute> { inclusive = true }`.
  - Inside `AuthRoute`: successful login/registration navigates to `MainShellRoute` with `popUpTo<AuthRoute> { inclusive = true }`.
  - Inside `MainShellRoute`: hosts `MoallemShell`, passing the active teacher badge label (`sessionState.teacherProfile?.badgeLabel`) and `onSignOut = { sessionRepository.signOut(); rootNavController.navigate(AuthRoute) { popUpTo<MainShellRoute> { inclusive = true } } }`.
- **Responsive Layouts (`840.dp` breakpoint)**:
  - **Splash**: Centered elevated brand card on Desktop with subtle feature summary pills; full-screen centered brand + tagline + CTA on Mobile.
  - **Onboarding**: Split two-column layout on Desktop (illustration/feature preview card on start side, Arabic copy + progress dots + buttons on end side); stacked vertical layout on Mobile.
  - **Auth**: Split two-column layout on Desktop (branded Moallem welcome panel with feature highlights + Auth form card); single-column scrollable form with compact brand header on Mobile.

### 7. Koin DI Updates (`di/AppModule.kt`, `PlatformModule.*.kt`)
- `platformModule` (Android/iOS/JVM): Add `single<SessionPreferences> { <Platform>SessionPreferences(...) }`.
- `sharedModule`: Add `singleOf(::SessionRepository)`, `viewModelOf(::OnboardingViewModel)`, and `viewModelOf(::AuthViewModel)`.

## Risks / Trade-offs

- **[Risk] Splash `delay(1200)` could feel slow during manual Desktop testing** → Mitigation: Provide an immediate `"ابدأ"` / `"متابعة"` button on the Splash screen alongside the 1.2s auto-redirect, and bypass Splash completely when `isAuthenticated == true`.
- **[Risk] Navigation back-button returning from Dashboard to Auth or Onboarding** → Mitigation: Always clear `SplashRoute`, `OnboardingRoute`, and `AuthRoute` using `popUpTo(...) { inclusive = true }` upon advancing.
- **[Risk] Local-only auth won't validate against a live server yet** → Mitigation: Isolate persistence behind `SessionRepository` / `SessionPreferences` so a future backend login endpoint only swaps the repository implementation without touching `AuthViewModel` or `AuthScreen`.

## Migration Plan

1. Keep existing `MoallemShell` inner `NavHost` and Issue #1 unit tests fully intact; only add optional `teacherBadgeText` and `onSignOut` parameters to `MoallemShell` / `SettingsPlaceholderScreen` with backward-compatible defaults.
2. Verify all unit tests and Desktop/Android builds pass (`:composeApp:jvmTest :composeApp:testDebugUnitTest :composeApp:assembleDebug :composeApp:jvmJar`).
