# Tasks: Class States (Upcoming, Completed, Missed) & Attendance Tracking

Refs #4 (from `github_issues_for_ai_agents.md`)

## 1. Attendance Models & Repository Lifecycle Mutations

- [x] 1.1 Create `AttendanceStatus`, `StudentAttendanceEntry`, `AttendanceSummary`, and `QrCheckInResult` in `composeApp/src/commonMain/kotlin/com/moalim/app/domain/model/AttendanceModels.kt`, and add optional `makeupForSessionId` / `createdMakeupSessionId` fields to `ClassSession` in `ScheduleModels.kt`
- [x] 1.2 Extend `ScheduleRepository` and `InMemoryScheduleRepository` with seeded Arabic student rosters (`MOALLEM-STU-xxx` QR codes) and mutations: `startAttendance`, `rescheduleClass`, `cancelClass`, `updateLessonNotes`, `markStudentAttendance`, `markAllPresent`, `checkInByQrCode`, `completeClass`, and `createMakeupClass` (strictly rejecting non-Missed/non-Cancelled sources)
- [x] 1.3 Add `refresh()` / reactive synchronization in `ScheduleViewModel` and `ScheduleScreen` so schedule views immediately reflect rescheduled, cancelled, completed, and newly created makeup classes

## 2. ViewModels, DI & Unit Tests

- [x] 2.1 Implement `ClassDetailViewModel` (`ClassDetailUiState`, dialog state for Reschedule/Cancel/Create Makeup, lesson notes draft/save, locked-by-default Completed roster editing toggle, and exclusive makeup creation) in `composeApp/src/commonMain/kotlin/com/moalim/app/ui/classdetail/ClassDetailViewModel.kt`
- [x] 2.2 Implement `AttendanceViewModel` (`AttendanceUiState`, live Present/Absent/Late counters, QR check-in with Arabic confirmation/error feedback, roster search, manual status toggles, bulk Mark All Present, and Finish & Save completion) in `composeApp/src/commonMain/kotlin/com/moalim/app/ui/attendance/AttendanceViewModel.kt`
- [x] 2.3 Register parameterized `ClassDetailViewModel` and `AttendanceViewModel` factories in `sharedModule` (`AppModule.kt`)
- [x] 2.4 Write unit tests in `composeApp/src/commonTest/kotlin/com/moalim/app/ClassLifecycleAndAttendanceTest.kt` verifying QR check-in (valid, already present, unknown), manual toggles & live counters, completing a class & locked/unlocked roster edits, rescheduling, cancelling with reason, and exclusive makeup class creation (succeeding on Missed/Cancelled and rejected on Upcoming/Live/Completed)

## 3. State-Aware Class Detail & Attendance UI

- [x] 3.1 Build responsive RTL `ClassDetailScreen` in `composeApp/src/commonMain/kotlin/com/moalim/app/ui/classdetail/ClassDetailScreen.kt` rendering dedicated views for Upcoming/Live (start attendance, reschedule dialog, cancel dialog), Completed (present/absent/late KPI cards, lesson notes editor, locked/editable student roster), and Missed/Cancelled (reason card + exclusive Create Makeup Class dialog)
- [x] 3.2 Build responsive RTL `AttendanceScreen` in `composeApp/src/commonMain/kotlin/com/moalim/app/ui/attendance/AttendanceScreen.kt` with live KPI counter bar, QR code check-in panel (with quick-pick test QR hint & feedback banner), searchable manual student roster with one-tap `حاضر` / `غائب` / `متأخر` toggles, Mark All Present, and Finish & Save button

## 4. Navigation Wiring, Cleanup & Verification

- [x] 4.1 Add `AttendanceRoute(val classId: String)` to `navigation/Routes.kt`, replace `ClassDetailStubScreen` with `ClassDetailScreen` and `AttendanceScreen` in `MoallemShell.kt` (making `LiveClassPill` observe `sessions` reactively), and remove obsolete `ui/schedule/ClassDetailStubScreen.kt`
- [x] 4.2 Run `.\gradlew.bat :composeApp:jvmTest :composeApp:testDebugUnitTest :composeApp:assembleDebug :composeApp:jvmJar` (with JDK 17+) and `openspec validate "issue-04-class-states-attendance" --strict` to confirm all builds and tests pass
