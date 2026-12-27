# Tasks: Weekly Schedule Dashboard & Side Class List

Refs #3 (from `github_issues_for_ai_agents.md`)

## 1. Date Dependency, Domain Models & Calendar Engine

- [x] 1.1 Add `kotlinx-datetime` (`0.7.1`) to `gradle/libs.versions.toml` and `commonMain` in `composeApp/build.gradle.kts`
- [x] 1.2 Define `SecondaryGrade`, `ClassSessionStatus`, `ClassSessionType`, `ClassStatusFilter`, and `ClassSession` in `composeApp/src/commonMain/kotlin/com/moalim/app/domain/model/ScheduleModels.kt`
- [x] 1.3 Implement `DateProvider` (`SystemDateProvider`) and Saturday–Friday RTL `CalendarCalculator` (weekly 7-day grid, monthly Saturday–Friday grid, Arabic weekday/month/date formatting) in `composeApp/src/commonMain/kotlin/com/moalim/app/domain/schedule/CalendarCalculator.kt`
- [x] 1.4 Implement reusable `ScheduleFilterEngine` in `composeApp/src/commonMain/kotlin/com/moalim/app/domain/schedule/ScheduleFilterEngine.kt` supporting grade filtering, status filtering (`قادمة` matching `UPCOMING` + `LIVE`, `فائتة / ملغاة` matching `MISSED` + `CANCELLED`), and per-date grade indicator mapping

## 2. Repository, ViewModel, DI & Unit Tests

- [x] 2.1 Implement `ScheduleRepository` and seeded `InMemoryScheduleRepository` in `composeApp/src/commonMain/kotlin/com/moalim/app/data/repository/ScheduleRepository.kt` covering all grades, statuses (`قادمة`, `جارية الآن`, `مكتملة`, `فائتة`, `ملغاة`), an `استثنائية` session, and at least one empty day
- [x] 2.2 Implement `ScheduleViewModel` (`CalendarViewMode`, `ScheduleUiState`, day selection, week/month switching, period navigation, jump to today, grade & status filters, clear filters) in `composeApp/src/commonMain/kotlin/com/moalim/app/ui/schedule/ScheduleViewModel.kt`
- [x] 2.3 Register `DateProvider`, `ScheduleRepository`, and `ScheduleViewModel` in `sharedModule` (`AppModule.kt`)
- [x] 2.4 Write unit tests in `composeApp/src/commonTest/kotlin/com/moalim/app/ScheduleViewModelTest.kt` verifying Saturday–Friday week/month grids, immediate day selection updates, grade & status filter combinations, empty-day handling, and class lookup by ID

## 3. Reusable Schedule UI Components & Dashboard

- [x] 3.1 Build reusable `ScheduleFilterBar` (grade chips `الكل`, `الأول الثانوي`, `الثاني الثانوي`, `الثالث الثانوي` + status chips `الكل`, `قادمة`, `مكتملة`, `فائتة / ملغاة`) in `composeApp/src/commonMain/kotlin/com/moalim/app/ui/schedule/ScheduleFilterBar.kt`
- [x] 3.2 Build reusable `ClassSessionCard` in `composeApp/src/commonMain/kotlin/com/moalim/app/ui/schedule/ClassSessionCard.kt` displaying the grade color bar, group name, grade label, time range, student count, `استثنائية` badge when applicable, and WCAG AA status badge
- [x] 3.3 Build responsive `ScheduleScreen` in `composeApp/src/commonMain/kotlin/com/moalim/app/ui/schedule/ScheduleScreen.kt` with Saturday–Friday RTL weekly/monthly calendar grid, grade indicator dots, Desktop side class list (`>= 840.dp`), Mobile below-calendar class list (`< 840.dp`), and Arabic empty state with filter reset action
- [x] 3.4 Build `ClassDetailStubScreen` in `composeApp/src/commonMain/kotlin/com/moalim/app/ui/schedule/ClassDetailStubScreen.kt` presenting full session details and status summary when a class card is clicked (ready for Issue #4 expansion)

## 4. Navigation Wiring & Verification

- [x] 4.1 Add type-safe `ClassDetailRoute(val classId: String)` to `navigation/Routes.kt`, wire `ScheduleScreen` and `ClassDetailStubScreen` in `MoallemShell.kt`, connect Desktop `LiveClassPill` to `ScheduleRepository.activeLiveSession()`, and remove unused `SchedulePlaceholderScreen` from `PlaceholderScreens.kt`
- [x] 4.2 Run `.\gradlew.bat :composeApp:jvmTest :composeApp:testDebugUnitTest :composeApp:assembleDebug :composeApp:jvmJar` (with JDK 17+) and `openspec validate "issue-03-weekly-schedule-dashboard" --strict` to confirm all builds and tests pass
