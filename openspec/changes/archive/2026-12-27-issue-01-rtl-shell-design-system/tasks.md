# Tasks: RTL Shell & Dark-First Design System

Refs #1 (from `github_issues_for_ai_agents.md`)

## 1. Dependencies, Fonts & Arabic Resources

- [x] 1.1 Bundle `Cairo` (SemiBold 600, Bold 700) and `IBM Plex Sans Arabic` (Regular 400, Medium 500, SemiBold 600) TTF font files in `composeApp/src/commonMain/composeResources/font/`
- [x] 1.2 Add Material icons dependency (`material-icons-extended`) to `gradle/libs.versions.toml` and `composeApp/build.gradle.kts` (or verify compatible version with Compose Multiplatform `1.10.3`)
- [x] 1.3 Update `composeApp/src/commonMain/composeResources/values/strings.xml` and `composeApp/src/androidMain/res/values/strings.xml` with Arabic branding (`مُعلّم`) and shell navigation labels

## 2. Theme Persistence & ViewModel Layer

- [x] 2.1 Define `AppThemeMode` (`DARK` default, `LIGHT` override for `"light"`) and `ThemePreferences` interface in `composeApp/src/commonMain/kotlin/com/moalim/app/data/preferences/ThemePreferences.kt`
- [x] 2.2 Implement synchronous `ThemePreferences` platform actuals/classes in `androidMain` (`SharedPreferences`), `iosMain` (`NSUserDefaults`), and `jvmMain` (`java.util.prefs.Preferences`) using key `moallem_theme`, and bind them in each `platformModule`
- [x] 2.3 Create `ThemeRepository` (singleton `StateFlow<AppThemeMode>`) and `ThemeViewModel` (`StateFlow<ThemeUiState>`, `toggleTheme()`, `setThemeMode()`) and register them in `sharedModule` (`AppModule.kt`)
- [x] 2.4 Write unit tests in `composeApp/src/commonTest/kotlin/com/moalim/app/ThemeViewModelTest.kt` covering default Dark mode, switching to Light and persisting `"light"`, reloading persisted Light mode on startup, and switching back to Dark

## 3. Dark-First RTL Design System & Shared Components

- [x] 3.1 Implement exact Dark (`#0B1120`, `#111827`, `#1E293B`, `#60A5FA`, `#0B1120`, `#F8FAFC`, `#CBD5E1`, `#94A3B8`), Light (`#F6F8FB`, `#2563EB`, `#0F172A`, `#475569`), and Grade Accent (`#2563EB`, `#16A34A`, `#EA580C`) tokens in `ui/theme/Color.kt` and `MoallemExtendedColors`
- [x] 3.2 Implement `rememberMoallemTypography()` in `ui/theme/Type.kt` mapping bundled `Cairo` to display/headline/title styles and `IBM Plex Sans Arabic` to body/label styles
- [x] 3.3 Update `MoallemTheme` in `ui/theme/Theme.kt` to provide `LocalLayoutDirection provides LayoutDirection.Rtl`, `LocalMoallemColors`, Dark/Light `MaterialTheme`, and Arabic typography
- [x] 3.4 Build reusable `MoallemDropdown` RTL selector composable in `ui/components/MoallemDropdown.kt` with a custom `ExpandMore` trailing indicator aligned for RTL

## 4. Adaptive Navigation Shell & Placeholder Destinations

- [x] 4.1 Replace starter routes in `navigation/Routes.kt` with type-safe `@Serializable` routes (`ScheduleRoute`, `GroupsRoute`, `StudentsRoute`, `PaymentsRoute`, `StatisticsRoute`, `SettingsRoute`) and remove obsolete starter files (`GreetingRepository.kt`, `HomeScreen.kt`, `DetailsScreen.kt`)
- [x] 4.2 Build `MoallemShell` in `ui/shell/MoallemShell.kt` with `840.dp` responsive breakpoint: Desktop top tab bar (`الجدول والحصص`, `المجموعات`, `الطلاب`, `المالية`, `الإحصائيات`), live class pill, theme toggle, and teacher badge (`أ. كريم المنصور • رياضيات`); Mobile compact header and fixed bottom bar (`الرئيسية`, `المجموعات`, `الطلاب`, `المالية`) with bottom content clearance
- [x] 4.3 Create clean Arabic placeholder screens for Schedule, Groups, Students, Payments, Statistics, and Settings (including a sample `MoallemDropdown` and grade accent swatches to verify tokens visually)
- [x] 4.4 Wire `App.kt` to observe `ThemeViewModel`, apply `MoallemTheme(darkTheme = uiState.isDarkTheme)`, and host `MoallemShell`

## 5. Platform Wiring & Verification

- [x] 5.1 Update `androidMain/MainActivity.kt` so `enableEdgeToEdge` syncs status/navigation bar icon contrast with the active Dark/Light theme without startup flash
- [x] 5.2 Update `jvmMain/main.kt` with Arabic window title (`مُعلّم`) and initial Desktop window size (`1200.dp x 780.dp`)
- [x] 5.3 Update `commonTest` to remove obsolete starter test references and verify navigation destination metadata & theme persistence tests
- [x] 5.4 Run `.\gradlew.bat :composeApp:jvmTest :composeApp:testDebugUnitTest :composeApp:assembleDebug :composeApp:jvmJar` (with JDK 17+) and `openspec validate "issue-01-rtl-shell-design-system"` to confirm all builds and tests pass
