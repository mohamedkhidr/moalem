# Proposal: RTL Shell & Dark-First Design System

Refs #1 · Closes #1 (from `github_issues_for_ai_agents.md`)

## Why

The initial KMP starter uses a placeholder English LTR Material theme and two sample screens (`HomeScreen` / `DetailsScreen`). Before implementing any teacher workflows (Schedule, Groups, Students, Payments, Statistics, or Settings), **مُعلّم (Moallem)** needs its foundational RTL Arabic layout, exact dark-first / light-toggleable design tokens, Arabic typography, persisted theme state, and adaptive Desktop/Mobile navigation shell so every subsequent issue builds on a single consistent foundation.

## What Changes

- **Strict RTL Arabic Foundation**: Enforce `LayoutDirection.Rtl` across the entire Compose Multiplatform UI hierarchy on Android, iOS, and Desktop (JVM), and set Arabic app branding (`مُعلّم`).
- **Dark-First Design System & Theme Persistence**:
  - Replace the placeholder `MoalimTheme` with the official Moallem dark (default) and light Material 3 color schemes plus extended tokens (`surfaceContainerLowest`, `surfaceContainerLow`, and grade accent colors `gradeOne`, `gradeTwo`, `gradeThree`).
  - Bundle `Cairo` (SemiBold 600, Bold 700) for headings and `IBM Plex Sans Arabic` (Regular 400, Medium 500, SemiBold 600) for body typography via Compose Resources.
  - Add an `expect`/`actual` theme preferences store persisting `moallem_theme` (`"dark"` default, `"light"` override) synchronously at startup across Android (`SharedPreferences`), iOS (`NSUserDefaults`), and Desktop (`java.util.prefs.Preferences`) so there is no light/dark flash on launch.
  - Add a shared `MoallemDropdown` composable (the Compose equivalent of styled custom select controls with an `expand_more` trailing icon) for consistent RTL form selectors across Issues #2–#10.
- **Adaptive Shared Navigation Shell**:
  - **BREAKING**: Replace the starter `HomeRoute` / `DetailsRoute` navigation graph with the Moallem top-level navigation destinations (`Schedule`, `Groups`, `Students`, `Payments`, `Statistics`, `Settings`) wired via type-safe `@Serializable` routes.
  - **Desktop / Wide layout** (`>= 840.dp`): Top navigation bar featuring the `مُعلّم` brand mark, 5 primary tabs (`الجدول والحصص`, `المجموعات`, `الطلاب`, `المالية`, `الإحصائيات`), a live class indicator pill, quick theme toggle, and teacher badge (`أ. كريم المنصور • رياضيات`).
  - **Mobile / Compact layout** (`< 840.dp`, Android/iOS or narrow Desktop window): Top app bar with brand/teacher/theme controls plus a fixed bottom navigation bar (`الرئيسية`, `المجموعات`, `الطلاب`, `المالية`) with bottom content clearance so content never hides behind navigation chrome.
  - Provide clean Arabic placeholder screens for each top-level destination until Issues #3, #5, #7, #9, and #10 implement their full features.

### Scope Across Targets

- **In Scope**:
  - `commonMain`: Design system tokens, typography, RTL theme wrapper, `ThemePreferences` interface & `ThemeViewModel`/`StateFlow`, `MoallemDropdown`, adaptive `MoallemShell`, type-safe top-level routes, placeholder Arabic views, and Koin DI registration.
  - `commonTest`: Unit tests for theme default/toggle/persistence behavior, color token contrast/mapping, and navigation tab state.
  - `androidMain`: `SharedPreferences`-backed `ThemePreferences`, edge-to-edge system bar icon contrast synced to active Dark/Light theme, Arabic app label.
  - `iosMain`: `NSUserDefaults`-backed `ThemePreferences`, Compose UIViewController hosting the RTL dark-first shell.
  - `jvmMain`: `java.util.prefs.Preferences`-backed `ThemePreferences`, Desktop window title (`مُعلّم`), responsive breakpoint switching as window resizes.
- **Out of Scope**:
  - Splash, Onboarding, and Authentication screens (Issue #2).
  - Real Schedule calendar/classes, Attendance, Groups, Students, Payments, Statistics charts, and full Settings form (Issues #3–#10).
  - Room KMP database schema and DAOs (introduced when domain entities begin in Issues #3–#7).

## Capabilities

### New Capabilities
- `design-system`: Strict RTL Arabic theming, exact dark-first and light color tokens, grade accent tokens, `Cairo` + `IBM Plex Sans Arabic` typography, reusable RTL dropdown selector, and flash-free `moallem_theme` persistence across Android, iOS, and Desktop.
- `app-shell`: Adaptive Desktop top-bar and Mobile bottom-bar navigation shell with live class pill, teacher badge, theme toggle access, and type-safe top-level routing across all primary sections.

### Modified Capabilities
<!-- None — this is the first OpenSpec change in the repository. -->

## Impact

- **Modified files**: `composeApp/build.gradle.kts`, `gradle/libs.versions.toml`, `composeApp/src/commonMain/kotlin/com/moalim/app/App.kt`, `ui/theme/Theme.kt`, `navigation/Routes.kt`, `di/AppModule.kt`, `androidMain/MainActivity.kt`, `androidMain/res/values/strings.xml`, `jvmMain/main.kt`, and `commonTest/ComposeAppCommonTest.kt`.
- **New files**: Bundled font resources under `composeApp/src/commonMain/composeResources/font/`, theme preference `expect`/`actual` storage, `MoallemTheme` tokens & typography files, `MoallemDropdown`, `MoallemShell`, `ThemeViewModel`, and Arabic placeholder screens.
- **Dependencies**: Adds `compose.materialIconsExtended` (or explicit `org.jetbrains.compose.material:material-icons-extended`) if needed for standard icons such as `ExpandMore`, `DarkMode`, `LightMode`, and navigation bar icons.
