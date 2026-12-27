# Tasks: Splash, Onboarding, and Authentication Flow

Refs #2 (from `github_issues_for_ai_agents.md`)

## 1. Session Persistence & Validation Domain Layer

- [x] 1.1 Define `TeacherProfile`, `SessionState`, and `SessionPreferences` interface in `composeApp/src/commonMain/kotlin/com/moalim/app/data/preferences/SessionPreferences.kt`
- [x] 1.2 Implement synchronous `SessionPreferences` across `androidMain` (`SharedPreferences`), `iosMain` (`NSUserDefaults`), and `jvmMain` (`java.util.prefs.Preferences`), and register them in each `platformModule`
- [x] 1.3 Create `SessionRepository` in `composeApp/src/commonMain/kotlin/com/moalim/app/data/repository/SessionRepository.kt` exposing `StateFlow<SessionState>` with `completeOnboarding()`, `login()`, `register()`, and `signOut()`
- [x] 1.4 Implement pure `AuthValidator` in `composeApp/src/commonMain/kotlin/com/moalim/app/domain/validation/AuthValidator.kt` supporting email, Arabic/Latin phone numbers, minimum 6-character password, confirmation matching, and teacher name/subject validation with Arabic error messages

## 2. ViewModels, DI & Unit Tests

- [x] 2.1 Implement `OnboardingViewModel` (`OnboardingUiState`, `nextStep()`, `previousStep()`, `goToStep()`, `skip()`, `complete()`) in `composeApp/src/commonMain/kotlin/com/moalim/app/ui/onboarding/OnboardingViewModel.kt`
- [x] 2.2 Implement `AuthViewModel` (`AuthMode`, `AuthUiState`, mode toggle, field updates clearing field errors, password visibility toggle, validated `submit()`) in `composeApp/src/commonMain/kotlin/com/moalim/app/ui/auth/AuthViewModel.kt`
- [x] 2.3 Register `SessionRepository`, `OnboardingViewModel`, and `AuthViewModel` in `sharedModule` (`AppModule.kt`)
- [x] 2.4 Write comprehensive unit tests in `composeApp/src/commonTest/kotlin/com/moalim/app/AuthAndOnboardingTest.kt` covering startup session states, onboarding stepping/skip persistence, Arabic validation errors (phone/email/password/mismatch/empty), login/register persistence, and sign-out behavior

## 3. Theme Error Tokens & Responsive Entry UI

- [x] 3.1 Add WCAG AA Dark and Light error color tokens (`error`, `onError`, `errorContainer`, `onErrorContainer`) to `ui/theme/Color.kt` and `ui/theme/Theme.kt`, and add Arabic strings for Splash, Onboarding, and Auth in `composeResources/values/strings.xml`
- [x] 3.2 Build responsive RTL `SplashScreen` in `composeApp/src/commonMain/kotlin/com/moalim/app/ui/onboarding/SplashScreen.kt` with `مُعلّم` brand mark, Arabic tagline, theme toggle, auto-redirect timer, and immediate fallback CTA
- [x] 3.3 Build responsive RTL `OnboardingScreen` in `composeApp/src/commonMain/kotlin/com/moalim/app/ui/onboarding/OnboardingScreen.kt` with 3 feature slides (Weekly Schedule, QR Attendance, Financial Tracking), progress indicators, Next/Back/Skip/Start actions, and Desktop split vs. Mobile stacked layouts
- [x] 3.4 Build responsive RTL `AuthScreen` in `composeApp/src/commonMain/kotlin/com/moalim/app/ui/auth/AuthScreen.kt` supporting Login (`تسجيل الدخول`) and Registration (`إنشاء حساب جديد`), accessible inline Arabic error states, password visibility toggle, and Desktop two-column vs. Mobile single-column layouts

## 4. Root Navigation Gating, Shell Wiring & Verification

- [x] 4.1 Add type-safe root entry routes (`SplashRoute`, `OnboardingRoute`, `AuthRoute`, `MainShellRoute`) to `navigation/Routes.kt` and update `App.kt` to boot returning authenticated users directly to `MainShellRoute` and first-time/signed-out users through `SplashRoute` → `OnboardingRoute` → `AuthRoute` → `MainShellRoute`
- [x] 4.2 Update `MoallemShell.kt` and `SettingsPlaceholderScreen` to display the active signed-in teacher badge (`fullName • subject`) and expose a Sign Out (`تسجيل الخروج`) action returning directly to `AuthRoute`
- [x] 4.3 Run `.\gradlew.bat :composeApp:jvmTest :composeApp:testDebugUnitTest :composeApp:assembleDebug :composeApp:jvmJar` (with JDK 17+) and `openspec validate "issue-02-splash-onboarding-auth" --strict` to confirm all builds and tests pass
