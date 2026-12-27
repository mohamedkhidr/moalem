# Design: Weekly Schedule Dashboard & Side Class List

## Context

See `proposal.md` (Why & Scope) and `specs/weekly-schedule/spec.md` for behavioral requirements.

Issue #1 delivered `MoallemTheme` (Dark-first RTL Arabic, grade accents `#2563EB`, `#16A34A`, `#EA580C`) and `MoallemShell` (Desktop top tabs `>= 840.dp`, Mobile bottom nav `< 840.dp`), while Issue #2 gated entry behind Splash/Onboarding/Auth. Currently `ScheduleRoute` renders `SchedulePlaceholderScreen`. Issue #3 replaces that placeholder with the real Weekly/Monthly Schedule Dashboard and introduces the shared class domain models, filter engine, and card components that Issue #4 (Class States & Attendance), Issue #5 (Group Details 1:1 parity), and Issue #8 (Add Exceptional Class) will reuse directly.

## Goals / Non-Goals

**Goals:**
- Add `kotlinx-datetime` (`0.7.1`) for deterministic, timezone-safe multiplatform calendar arithmetic across Android, iOS, and Desktop.
- Model grades, class statuses, class types, and status filters in reusable shared domain types so Home Schedule (Issue #3) and Group Details (Issue #5) share a single source of truth for filtering and badge rendering.
- Build a pure Saturday–Friday RTL `CalendarCalculator` supporting both Weekly (`7` cells) and Monthly (`35` or `42` cells) grids with Arabic weekday/month formatting.
- Deliver a responsive `ScheduleScreen`: two-pane layout (Calendar + Filters alongside Side Class List) on Desktop (`>= 840.dp`) and stacked layout (Calendar + Filters above Below-Calendar Class List) on Mobile (`< 840.dp`).
- Wire `ClassDetailRoute(classId: String)` inside `MoallemShell`'s `NavHost` so clicking any class card navigates cleanly to that class's detail/state view and preserves schedule state on back.

**Non-Goals:**
- Full attendance taking (QR scanner + present/absent/late toggles), lesson notes editing, or makeup class creation (deferred to Issue #4).
- Room KMP SQLite schema & DAOs (deferred until multi-entity CRUD begins in Issues #4–#7; `ScheduleRepository` defines the exact interface Room will back).

## Decisions

### 1. Multiplatform Date & Time (`kotlinx-datetime` `0.7.1`)
- **Decision**: Add `kotlinx-datetime = "0.7.1"` (`org.jetbrains.kotlinx:kotlinx-datetime`) to `gradle/libs.versions.toml` and `commonMain` dependencies in `composeApp/build.gradle.kts`.
  - Note: In `kotlinx-datetime 0.7.x`, `Clock.System` lives in `kotlin.time.Clock` (or `kotlinx.datetime.Clock` if needed; use `kotlin.time.Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).date` with `@OptIn(kotlin.time.ExperimentalTime::class)` wrapped inside a tiny `DateProvider` interface so tests can inject a deterministic fixed `LocalDate`!).
- **Rationale**: Injecting `DateProvider` (`fun today(): LocalDate`) keeps every calendar and ViewModel test 100% deterministic regardless of the host machine's wall clock.

### 2. Shared Schedule Domain Models (`domain/model/ScheduleModels.kt`)
- **Decision**: Define clean, immutable enums and data classes shared by Issues #3, #4, #5, and #8:
  ```kotlin
  enum class SecondaryGrade(val arabicLabel: String) {
      GRADE_ONE("الأول الثانوي"),
      GRADE_TWO("الثاني الثانوي"),
      GRADE_THREE("الثالث الثانوي"),
  }

  enum class ClassSessionStatus(val arabicLabel: String) {
      UPCOMING("قادمة"),
      LIVE("جارية الآن"),
      COMPLETED("مكتملة"),
      MISSED("فائتة"),
      CANCELLED("ملغاة"),
  }

  enum class ClassSessionType(val arabicLabel: String?) {
      REGULAR(null),
      EXCEPTIONAL("استثنائية"),
      MAKEUP("تعويضية"),
  }

  enum class ClassStatusFilter(val arabicLabel: String) {
      ALL("الكل"),
      UPCOMING("قادمة"),
      COMPLETED("مكتملة"),
      MISSED_OR_CANCELLED("فائتة / ملغاة"),
  }

  data class ClassSession(
      val id: String,
      val groupId: String,
      val groupName: String,
      val grade: SecondaryGrade,
      val date: LocalDate,
      val startTimeLabel: String,
      val endTimeLabel: String,
      val studentCount: Int,
      val status: ClassSessionStatus,
      val type: ClassSessionType = ClassSessionType.REGULAR,
      val topicNote: String? = null,
      val cancellationReason: String? = null,
  )
  ```
- **Rationale**: Keeping `ClassSessionStatus` (lifecycle state) separate from `ClassSessionType` (`REGULAR`, `EXCEPTIONAL`, `MAKEUP`) ensures an upcoming exceptional class can display both `قادمة` and `استثنائية` cleanly, and directly models Issue #4 & Issue #8 invariants.

### 3. Reusable Filter & Calendar Engines (`domain/schedule/`)
- **`ScheduleFilterEngine`**:
  - `matchesStatus(status: ClassSessionStatus, filter: ClassStatusFilter): Boolean`:
    - `ALL` → `true`
    - `UPCOMING` → `status == UPCOMING || status == LIVE`
    - `COMPLETED` → `status == COMPLETED`
    - `MISSED_OR_CANCELLED` → `status == MISSED || status == CANCELLED`
  - `filterSessions(sessions, gradeFilter: SecondaryGrade?, statusFilter: ClassStatusFilter): List<ClassSession>`
  - `filterForDate(sessions, date, gradeFilter, statusFilter): List<ClassSession>`
  - `gradesByDate(sessions, gradeFilter, statusFilter): Map<LocalDate, List<SecondaryGrade>>` (drives calendar indicator dots so dots stay in sync with active filters!).
- **`CalendarCalculator`**:
  - Week starts on **Saturday (`DayOfWeek.SATURDAY`)** and ends on **Friday (`DayOfWeek.FRIDAY`)**.
  - `daysFromSaturday(dayOfWeek: DayOfWeek): Int` maps `SATURDAY -> 0, SUNDAY -> 1, MONDAY -> 2, TUESDAY -> 3, WEDNESDAY -> 4, THURSDAY -> 5, FRIDAY -> 6`.
  - `weekDaysContaining(anchorDate: LocalDate): List<LocalDate>` returns the 7 consecutive days Saturday–Friday containing `anchorDate`.
  - `monthGridDays(year: Int, month: Month): List<CalendarDayCell>` returns full Saturday–Friday weeks covering the month (with `isInDisplayedMonth` flag).
  - Arabic date formatting helpers: `formatFullArabicDate(date: LocalDate)` (e.g., `"الأحد، 27 ديسمبر 2026"`), `formatArabicMonthYear(year, month)` (e.g., `"ديسمبر 2026"`), and `ARABIC_WEEKDAYS_SAT_TO_FRI = listOf("السبت", "الأحد", "الإثنين", "الثلاثاء", "الأربعاء", "الخميس", "الجمعة")`.

### 4. `ScheduleRepository` & Realistic Seeded Data (`data/repository/ScheduleRepository.kt`)
- **Decision**: Define `interface ScheduleRepository` exposing:
  - `val sessions: StateFlow<List<ClassSession>>`
  - `fun getSessionById(id: String): ClassSession?`
  - `fun activeLiveSession(): ClassSession?`
- Provide `InMemoryScheduleRepository(dateProvider: DateProvider)` seeded relative to `dateProvider.today()`'s Saturday–Friday week so no matter what date the app runs on:
  - Today has realistic sessions including a `LIVE` (`جارية الآن`) session, an `UPCOMING` (`قادمة`) session, and a `COMPLETED` (`مكتملة`) session across multiple grades.
  - Other days in the current week include `MISSED` (`فائتة`), `CANCELLED` (`ملغاة`), and `EXCEPTIONAL` (`استثنائية`) classes across all three secondary grades (`الأول الثانوي`, `الثاني الثانوي`, `الثالث الثانوي`).
  - At least one day in the week (e.g., Thursday or Friday depending on today) intentionally has zero classes so teachers and reviewers can immediately see and test the Arabic empty state.

### 5. `ScheduleViewModel` & `UiState` (`ui/schedule/ScheduleViewModel.kt`)
- **State**:
  ```kotlin
  enum class CalendarViewMode(val arabicLabel: String) {
      WEEKLY("أسبوعي"),
      MONTHLY("شهري"),
  }

  data class ScheduleUiState(
      val today: LocalDate,
      val selectedDate: LocalDate,
      val displayedAnchorDate: LocalDate,
      val calendarMode: CalendarViewMode = CalendarViewMode.WEEKLY,
      val selectedGrade: SecondaryGrade? = null, // null == الكل
      val selectedStatusFilter: ClassStatusFilter = ClassStatusFilter.ALL,
      val visibleDays: List<CalendarDayCell> = emptyList(),
      val indicatorsByDate: Map<LocalDate, List<SecondaryGrade>> = emptyMap(),
      val selectedDaySessions: List<ClassSession> = emptyList(),
      val totalSessionsOnSelectedDay: Int = 0,
      val headerTitle: String = "",
      val selectedDateLabel: String = "",
  ) {
      val hasActiveFilters: Boolean
          get() = selectedGrade != null || selectedStatusFilter != ClassStatusFilter.ALL
  }
  ```
- **Actions**:
  - `selectDate(date: LocalDate)` (immediately updates `selectedDate`, `selectedDateLabel`, `selectedDaySessions`, and syncs `displayedAnchorDate` if selecting an adjacent-month cell in Monthly mode)
  - `setCalendarMode(mode: CalendarViewMode)`
  - `navigatePreviousPeriod()` (shifts `-7` days in Weekly or `-1` month in Monthly)
  - `navigateNextPeriod()` (shifts `+7` days in Weekly or `+1` month in Monthly)
  - `jumpToToday()`
  - `selectGradeFilter(grade: SecondaryGrade?)`
  - `selectStatusFilter(filter: ClassStatusFilter)`
  - `clearFilters()`
- Because `ScheduleViewModel` derives its state synchronously from `scheduleRepository.sessions` + user filter/date selections (using `MutableStateFlow` updates), both UI frame-1 rendering and `commonTest` assertions are completely synchronous and deterministic.

### 6. Reusable UI Components & Navigation (`ui/schedule/`, `navigation/Routes.kt`, `ui/shell/MoallemShell.kt`)
- **Reusable Components (designed for Issue #5 Group Details parity)**:
  - `ScheduleFilterBar.kt`: Grade filter chips (`الكل`, `الأول الثانوي`, `الثاني الثانوي`, `الثالث الثانوي`) and Status filter chips (`الكل`, `قادمة`, `مكتملة`, `فائتة / ملغاة`) with grade accent dots and selected highlights.
  - `ClassSessionCard.kt`: Renders the vertical grade color bar (`#2563EB`, `#16A34A`, `#EA580C`), group name, grade tag, time range, student count (`XX طالب`), optional `استثنائية` / `تعويضية` type pill, and WCAG AA semantic status badge (`قادمة`, `جارية الآن`, `مكتملة`, `فائتة`, `ملغاة`), clickable to open `ClassDetailRoute(session.id)`.
- **Navigation**:
  - Add `@Serializable data class ClassDetailRoute(val classId: String)` to `navigation/Routes.kt`.
  - In `MoallemShell.kt`:
    - Replace `SchedulePlaceholderScreen()` with `ScheduleScreen(onClassClick = { id -> navController.navigate(ClassDetailRoute(id)) })`.
    - Add `composable<ClassDetailRoute>` rendering `ClassDetailStubScreen(session = scheduleRepository.getSessionById(route.classId), onBack = { navController.popBackStack() })` showing the session's full state summary (`قادمة` / `جارية الآن` / `مكتملة` / `فائتة` / `ملغاة`) ready to be expanded into full attendance & makeup creation in Issue #4.
    - Connect the Desktop top bar's `LiveClassPill` to `scheduleRepository.activeLiveSession()` so clicking it opens the live class directly (and hides or dims gracefully when no live class is running).
- **Koin DI (`di/AppModule.kt`)**:
  - Register `single<DateProvider> { SystemDateProvider }`, `single<ScheduleRepository> { InMemoryScheduleRepository(get()) }`, and `viewModelOf(::ScheduleViewModel)`.

## Risks / Trade-offs

- **[Risk] `kotlinx-datetime 0.7.1` `Clock` moved to `kotlin.time.Clock` (`@ExperimentalTime`)** → Mitigation: Isolate `Clock.System.now()` strictly inside `SystemDateProvider` with `@OptIn(ExperimentalTime::class)` so the rest of the codebase only touches stable `LocalDate` / `DayOfWeek` / `Month` APIs.
- **[Risk] Status badge contrast across both Dark (`#0B1120`) and Light (`#F6F8FB`) themes** → Mitigation: Define dedicated paired badge container/content tokens for both Dark and Light modes (blue/emerald/slate/amber/coral) that satisfy WCAG AA (`>= 4.5:1`).
- **[Risk] Back navigation from `ClassDetailRoute` resetting selected day** → Mitigation: Keep `ScheduleViewModel` scoped to `ScheduleRoute` in `NavHost` (`composable<ScheduleRoute>`) so popping `ClassDetailRoute` restores the exact selected day, calendar view mode, and active filters.

## Migration Plan

1. Replace `SchedulePlaceholderScreen` usage in `MoallemShell.kt` with `ScheduleScreen` (removing unused `SchedulePlaceholderScreen` from `PlaceholderScreens.kt`).
2. Keep existing Issue #1 and Issue #2 tests passing without regressions.
3. Verify compilation and all tests across Desktop and Android (`:composeApp:jvmTest :composeApp:testDebugUnitTest :composeApp:assembleDebug :composeApp:jvmJar`).
