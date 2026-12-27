# Design: Class States (Upcoming, Completed, Missed) & Attendance Tracking

## Context

See `proposal.md` (Why & Scope) and `specs/class-lifecycle/spec.md`, `specs/attendance-tracking/spec.md` for behavioral requirements.

Issue #3 introduced `ScheduleModels`, `ScheduleRepository` (`InMemoryScheduleRepository`), `ScheduleViewModel`, `ScheduleScreen`, `ClassDetailRoute(classId)`, and `ClassDetailStubScreen`. Issue #4 upgrades `ClassDetailRoute` into full state-aware lifecycle management (**Upcoming/Live**, **Completed**, and **Missed/Cancelled**) and adds `AttendanceRoute(classId)` for real-time QR + manual check-in.

## Goals / Non-Goals

**Goals:**
- Provide dedicated, clear RTL Arabic UIs for all three class lifecycle states (**Upcoming/Live**, **Completed**, **Missed/Cancelled**) across wide Desktop (`>= 840.dp`) and compact Mobile (`< 840.dp`) viewports.
- Enforce the product invariant in both UI and domain/repository layers that **Makeup classes (`ClassSessionType.MAKEUP`) can ONLY be created from `MISSED` or `CANCELLED` class sessions**.
- Provide an instant-feedback Attendance Tracking screen with live Present/Absent/Late counters, QR code check-in (with clear success/duplicate/error Arabic feedback), searchable manual roster toggles, bulk Mark All Present, and Finish & Save transitioning the session to `COMPLETED`.
- Keep `ScheduleViewModel` and `MoallemShell` (live class pill) reactively synchronized whenever `ScheduleRepository` mutates a class session or adds a makeup class.

**Non-Goals:**
- Native CameraX / AVFoundation hardware barcode frame streaming (deferred to a native camera bridge; the QR check-in action accepts any scanned/entered code string so a future camera sheet simply calls `viewModel.submitQrCode(scannedText)`).
- Room KMP SQLite persistence (kept behind `ScheduleRepository` interface so Room DAOs drop in seamlessly later).

## Decisions

### 1. Attendance & Lifecycle Domain Models (`domain/model/AttendanceModels.kt`, `ScheduleModels.kt`)
- **Decision**: Introduce immutable attendance models in `commonMain`:
  ```kotlin
  enum class AttendanceStatus(val arabicLabel: String) {
      PRESENT("حاضر"),
      ABSENT("غائب"),
      LATE("متأخر"),
  }

  data class StudentAttendanceEntry(
      val studentId: String,
      val studentName: String,
      val qrCode: String,
      val status: AttendanceStatus = AttendanceStatus.ABSENT,
  )

  data class AttendanceSummary(
      val total: Int,
      val presentCount: Int,
      val absentCount: Int,
      val lateCount: Int,
  ) {
      val attendedCount: Int get() = presentCount + lateCount
      val attendancePercent: Int
          get() = if (total == 0) 0 else ((attendedCount * 100) / total)
  }

  sealed interface QrCheckInResult {
      data class CheckedIn(val studentName: String) : QrCheckInResult
      data class AlreadyPresent(val studentName: String) : QrCheckInResult
      data class NotFound(val code: String) : QrCheckInResult
  }
  ```
- Extend `ClassSession` in `ScheduleModels.kt` with optional `makeupForSessionId: String? = null` and `createdMakeupSessionId: String? = null` so a Missed/Cancelled class can display a link/badge once its makeup class has been scheduled.

### 2. Extended `ScheduleRepository` (`data/repository/ScheduleRepository.kt`)
- **Decision**: Expand `ScheduleRepository` with reactive roster and class lifecycle mutations:
  - `val attendanceByClass: StateFlow<Map<String, List<StudentAttendanceEntry>>>`
  - `fun getAttendanceForClass(classId: String): List<StudentAttendanceEntry>`
  - `fun startAttendance(classId: String): Boolean` (transitions `UPCOMING` → `LIVE`)
  - `fun rescheduleClass(classId: String, newDate: LocalDate, newStartTime: String, newEndTime: String): Boolean`
  - `fun cancelClass(classId: String, reason: String): Boolean` (transitions to `CANCELLED` with reason)
  - `fun updateLessonNotes(classId: String, notes: String)`
  - `fun markStudentAttendance(classId: String, studentId: String, status: AttendanceStatus)`
  - `fun markAllPresent(classId: String)`
  - `fun checkInByQrCode(classId: String, rawCode: String): QrCheckInResult` (case-insensitive trimmed lookup; if enrolled and not yet `PRESENT`, marks `PRESENT` and returns `CheckedIn`; if already `PRESENT`, returns `AlreadyPresent`; otherwise `NotFound`)
  - `fun completeClass(classId: String, lessonNotes: String? = null): Boolean` (transitions to `COMPLETED`, optionally saving notes)
  - `fun createMakeupClass(sourceClassId: String, date: LocalDate, startTimeLabel: String, endTimeLabel: String, topicNote: String? = null): ClassSession?`
    - **CRITICAL INVARIANT**: Validates `source.status == ClassSessionStatus.MISSED || source.status == ClassSessionStatus.CANCELLED`. Returns `null` if called on `UPCOMING`, `LIVE`, or `COMPLETED`! Creates a new `ClassSession` with `type = ClassSessionType.MAKEUP`, `status = ClassSessionStatus.UPCOMING`, `makeupForSessionId = source.id`, seeds its attendance roster from the same group, links `source.createdMakeupSessionId`, and emits the updated `sessions` list.
- Seed each class in `InMemoryScheduleRepository` with realistic Arabic student rosters (with unique `MOALLEM-STU-xxx` QR codes, and pre-populated realistic Present/Absent/Late records on already-`COMPLETED` classes so Completed summary cards show rich metrics right away!).

### 3. Reactive `ScheduleViewModel` Synchronization (`ui/schedule/ScheduleViewModel.kt`)
- **Decision**: Add `fun refresh()` (or collect `scheduleRepository.sessions` in `viewModelScope` / expose `combine` or `init { viewModelScope.launch { scheduleRepository.sessions.collect { rebuildState() } } }` — wait: to keep unit tests 100% synchronous without requiring `Dispatchers.Main` setup while ALSO staying reactive in Compose, `ScheduleViewModel` can compute a derived `Flow` or trigger `refresh()` AND observe `scheduleRepository.sessions` via `LaunchedEffect(sessions)` in `ScheduleScreen` or `combine`! Wait: `val uiState` updated via `refresh()` on `LaunchedEffect(allSessions)` inside `ScheduleScreen` PLUS `ScheduleViewModel.refresh()` is dead simple, zero-boilerplate, works synchronously in `commonTest` without `Dispatchers.setMain`, AND updates immediately in Compose whenever `scheduleRepository.sessions` emits a reschedule, cancel, complete, or new makeup class!).
- **Rationale**: Keeps `ScheduleViewModelTest` rock-solid and 100% synchronous while guaranteeing `ScheduleScreen` and `MoallemShell`'s `LiveClassPill` (via `collectAsStateWithLifecycle()`) immediately reflect every repository mutation.

### 4. ViewModel Contracts (`ClassDetailViewModel`, `AttendanceViewModel`)
- **`ClassDetailViewModel(private val classId: String, private val scheduleRepository: ScheduleRepository, private val dateProvider: DateProvider) : ViewModel()`**:
  - `ClassDetailUiState`:
    - `session: ClassSession?`
    - `roster: List<StudentAttendanceEntry>`
    - `summary: AttendanceSummary`
    - `lessonNotesDraft: String`
    - `isRosterUnlockedForEditing: Boolean = false` (Completed classes start locked!)
    - `activeDialog: ClassDetailDialog?` (`RESCHEDULE`, `CANCEL`, `CREATE_MAKEUP`)
    - `feedbackMessage: String?`
    - `createdMakeupSession: ClassSession?`
  - Actions:
    - `refreshFromRepository()`
    - `startAttendance(): Boolean`
    - `openDialog(dialog)`, `dismissDialog()`
    - `confirmReschedule(newDate: LocalDate, startTime: String, endTime: String)`
    - `confirmCancel(reason: String)`
    - `confirmCreateMakeup(date: LocalDate, startTime: String, endTime: String, note: String)`
    - `onLessonNotesChange(text: String)`, `saveLessonNotes()`
    - `toggleRosterEditLock()`
    - `updateRosterStatus(studentId: String, status: AttendanceStatus)` (only active when unlocked!)
    - `clearFeedback()`
- **`AttendanceViewModel(private val classId: String, private val scheduleRepository: ScheduleRepository) : ViewModel()`**:
  - `AttendanceUiState`:
    - `session: ClassSession?`
    - `roster: List<StudentAttendanceEntry>`
    - `filteredRoster: List<StudentAttendanceEntry>`
    - `summary: AttendanceSummary`
    - `searchQuery: String = ""`
    - `qrInput: String = ""`
    - `qrFeedback: QrFeedbackBanner? = null` (`message: String, isError: Boolean`)
    - `isCompleted: Boolean = false`
  - Actions:
    - `onSearchQueryChange(query: String)`
    - `onQrInputChange(code: String)`
    - `submitQrCode(code: String = uiState.value.qrInput)`
    - `markStudent(studentId: String, status: AttendanceStatus)`
    - `markAllPresent()`
    - `finishAndCompleteClass(): Boolean`

### 5. Navigation & Koin Parameterized ViewModels (`Routes.kt`, `MoallemShell.kt`, `AppModule.kt`)
- **Routes**:
  - Keep `ClassDetailRoute(val classId: String)`
  - Add `@Serializable data class AttendanceRoute(val classId: String)`
- **Koin**:
  - `viewModel { (classId: String) -> ClassDetailViewModel(classId, get(), get()) }`
  - `viewModel { (classId: String) -> AttendanceViewModel(classId, get()) }`
  - Passed via `koinViewModel(parameters = { parametersOf(route.classId) })` in `MoallemShell.kt`.
- **Navigation Flow**:
  - `ScheduleScreen` → clicks card → `ClassDetailRoute(classId)`
  - `ClassDetailScreen` (Upcoming/Live) → clicks `بدء تسجيل الحضور` → calls `startAttendance()` → navigates to `AttendanceRoute(classId)`
  - `AttendanceScreen` → clicks `إنهاء الحصة وحفظ الحضور` → calls `finishAndCompleteClass()` → pops back to `ClassDetailRoute(classId)` which immediately renders the `مكتملة` (Completed) view with accurate summary metrics!
  - `ClassDetailScreen` (Missed/Cancelled) → creates makeup class → optionally lets the teacher tap `"فتح الحصة التعويضية"` to jump straight to the new makeup class or return to the Weekly Schedule where it appears with the `تعويضية` badge!

## Risks / Trade-offs

- **[Risk] Passing `classId` into `koinViewModel` across `NavHost` entries** → Mitigation: Use Koin's standard `parametersOf(route.classId)` paired with `key = route.classId` so each class ID gets its own clean ViewModel instance without leaking state between different classes.
- **[Risk] Reschedule/Makeup date entry usability on Desktop & Mobile without external date-picker libraries** → Mitigation: Provide intuitive date selection pills (next 7–14 days formatted in Arabic with day name + date) plus preset/editable Arabic time slots inside the Reschedule and Create Makeup dialogs so teachers can pick a valid date & time cleanly with zero invalid date strings!
- **[Risk] `LiveClassPill` staying stale in `MoallemShell`** → Mitigation: Collect `scheduleRepository.sessions.collectAsStateWithLifecycle()` inside `MoallemShell` so starting or finishing a class immediately shows/hides the live class pill in the Desktop top bar.

## Migration Plan

1. Delete `ui/schedule/ClassDetailStubScreen.kt` once `ui/classdetail/ClassDetailScreen.kt` replaces it in `MoallemShell.kt`.
2. Update `ScheduleRepository` and keep all existing Issue #1, #2, and #3 unit tests passing with zero regressions.
3. Verify compilation and all tests across Desktop and Android (`:composeApp:jvmTest :composeApp:testDebugUnitTest :composeApp:assembleDebug :composeApp:jvmJar`).
