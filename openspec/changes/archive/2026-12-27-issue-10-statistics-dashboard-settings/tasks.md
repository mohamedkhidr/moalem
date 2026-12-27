# Tasks: Statistics Dashboard & Settings

Refs #10 (from `github_issues_for_ai_agents.md`)

## 1. ViewModels, DI & Unit Tests
- [x] 1.1 Implement `StatisticsViewModel` (live attendance trends, grade/group revenue breakdown, class completion vs. missed/cancelled metrics) in `composeApp/src/commonMain/kotlin/com/moalim/app/ui/statistics/StatisticsViewModel.kt`
- [x] 1.2 Implement `SettingsViewModel` (teacher profile, `moallem_theme` sync, notification & QR attendance toggles) in `composeApp/src/commonMain/kotlin/com/moalim/app/ui/settings/SettingsViewModel.kt`
- [x] 1.3 Register `PaymentsViewModel`, `StatisticsViewModel`, and `SettingsViewModel` in `AppModule.kt`
- [x] 1.4 Write unit tests in `composeApp/src/commonTest/kotlin/com/moalim/app/StatisticsAndSettingsTest.kt` verifying live analytics computation and Settings theme/preference toggles

## 2. Statistics & Settings UI, Cleanup & Full Verification
- [x] 2.1 Build responsive RTL `StatisticsScreen` and `SettingsScreen` in `composeApp/src/commonMain/kotlin/com/moalim/app/ui/`
- [x] 2.2 Wire `StatisticsScreen` and `SettingsScreen` in `MoallemShell.kt` and delete obsolete `ui/screens/PlaceholderScreens.kt`
- [x] 2.3 Run full `.\gradlew.bat :composeApp:jvmTest :composeApp:testDebugUnitTest :composeApp:assembleDebug :composeApp:jvmJar` (with JDK 17+) and `openspec validate --all --strict`
