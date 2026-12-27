# Proposal: Splash, Onboarding, and Authentication Flow

Refs #2 · Closes #2 (from `github_issues_for_ai_agents.md`)

## Why

Currently `App.kt` boots directly into the main `MoallemShell` without an onboarding experience or teacher authentication gate. Issue #2 introduces the complete first-run and returning-user entry journey (**Splash → Onboarding → Auth → Weekly Schedule Dashboard**) in strict RTL Arabic dark-first styling so new teachers discover Moallem's core features and sign in or register cleanly, while returning authenticated teachers land straight on their dashboard.

## What Changes

- **Root App Entry & Session Gating**:
  - **BREAKING**: Introduce a root entry navigation graph in `App.kt` managing `SplashRoute`, `OnboardingRoute`, `AuthRoute`, and `MainShellRoute` (`MoallemShell`), driven synchronously by persisted onboarding and authentication state.
  - Returning authenticated users bypass Onboarding and Auth and land directly on the Weekly Schedule Dashboard (`MoallemShell`).
- **Splash Screen (Desktop & Mobile)**:
  - Displays the `مُعلّم` brand mark, Arabic tagline, subtle theme toggle, and automatic redirect (with an immediate fallback CTA button) to Onboarding (first run), Auth (onboarding completed, signed out), or the Weekly Schedule Dashboard (authenticated).
- **Multi-Step RTL Onboarding**:
  - 3-step RTL horizontal stepper/carousel highlighting:
    1. **Weekly Schedule Management (`إدارة الجدول والحصص`)**
    2. **QR & Fast Attendance Tracking (`تسجيل الحضور بـ QR`)**
    3. **Financial & Subscription Tracking (`متابعة المالية والاشتراكات`)**
  - Includes step progress indicators, Next (`التالي`), Back (`السابق`), Skip (`تخطي`), and Start (`ابدأ الآن`) actions, persisting onboarding completion across restarts.
  - Adapts cleanly between a split Desktop showcase layout (`>= 840.dp`) and a vertical Mobile layout (`< 840.dp`).
- **Authentication Flow (Login & Registration)**:
  - Segmented/tabbed Login (`تسجيل الدخول`) and Registration (`إنشاء حساب جديد`) modes in a responsive card layout (two-column branded panel + form on Desktop, focused full-screen form on Mobile).
  - Supports **phone number or email** identifier + password (with visibility toggle), plus teacher full name and subject (`المادة الدراسية`) during registration.
  - Performs immediate client-side validation with clear Arabic inline error messages and accessible WCAG AA error colors in both Dark and Light themes.
  - Persists the authenticated teacher session locally (with a clean `AuthRepository` boundary ready for Ktor backend integration) and routes directly into the Weekly Schedule Dashboard, displaying the signed-in teacher's name and subject in the shell teacher badge.
  - Adds a Sign Out (`تسجيل الخروج`) action in `SettingsPlaceholderScreen` so users can clear their session and return to Auth cleanly.

### Scope Across Targets

- **In Scope**:
  - `commonMain`: `SessionPreferences` interface, `SessionRepository`, `AuthValidator`, `SplashViewModel`, `OnboardingViewModel`, `AuthViewModel`, responsive RTL `SplashScreen`, `OnboardingScreen`, `AuthScreen`, root entry navigation in `App.kt`, Koin registrations, and Arabic strings/error messages.
  - `commonTest`: Unit tests covering startup routing decisions (first-run, onboarded-unauthenticated, authenticated), onboarding progression/skip persistence, Arabic validation rules (empty/invalid phone/email, short password, password confirmation, missing name/subject), login/register success & error states, and sign-out reset.
  - `androidMain`: `SharedPreferences`-backed `SessionPreferences` bound in `platformModule`.
  - `iosMain`: `NSUserDefaults`-backed `SessionPreferences` bound in `platformModule`.
  - `jvmMain`: `java.util.prefs.Preferences`-backed `SessionPreferences` bound in `platformModule`.
- **Out of Scope**:
  - Remote OAuth, SMS OTP verification, or live backend API endpoints (local offline-first auth repository is used behind `AuthRepository` so future Ktor endpoints drop in cleanly without UI/ViewModel rewrites).
  - Weekly Schedule calendar implementation (Issue #3) and full Settings form (Issue #10).

## Capabilities

### New Capabilities
- `onboarding`: First-run Splash screen with automatic state-based redirection and a responsive 3-step RTL Arabic onboarding stepper showcasing schedule, QR attendance, and financial management with persistent completion state.
- `user-auth`: Responsive RTL Arabic login and registration flow accepting phone or email plus password, with accessible Arabic validation feedback, persisted local teacher session, dashboard redirect, and sign-out support.

### Modified Capabilities
<!-- None — `app-shell` and `design-system` requirements remain unchanged; `App.kt` gates `MoallemShell` behind the new entry flow. -->

## Impact

- **Modified files**: `composeApp/src/commonMain/kotlin/com/moalim/app/App.kt`, `navigation/Routes.kt`, `di/AppModule.kt`, `ui/theme/Color.kt`, `ui/theme/Theme.kt`, `ui/shell/MoallemShell.kt`, `ui/screens/PlaceholderScreens.kt`, `composeResources/values/strings.xml`, and `PlatformModule.{android,ios,jvm}.kt`.
- **New files**: `data/preferences/SessionPreferences.kt` (+ Android/iOS/JVM implementations), `data/repository/SessionRepository.kt`, `domain/validation/AuthValidator.kt`, `ui/onboarding/SplashScreen.kt`, `ui/onboarding/OnboardingScreen.kt`, `ui/onboarding/OnboardingViewModel.kt`, `ui/auth/AuthScreen.kt`, `ui/auth/AuthViewModel.kt`, and unit tests in `commonTest`.
- **Dependencies**: No new third-party Gradle dependencies required (uses existing Compose Multiplatform, Material 3, ViewModel, Navigation Compose, Koin, and Coroutines).
