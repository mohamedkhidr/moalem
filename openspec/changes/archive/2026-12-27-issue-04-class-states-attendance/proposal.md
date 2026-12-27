# Proposal: Class States (Upcoming, Completed, Missed) & Attendance Tracking

Refs #4 · Closes #4 (from `github_issues_for_ai_agents.md`)

## Why

Issue #3 wired clicking any class card on the Weekly Schedule Dashboard to a read-only `ClassDetailStubScreen`. Teachers now need full, state-aware class management across every lifecycle state (**Upcoming / Live**, **Completed**, and **Missed / Cancelled**)—including rescheduling, cancellation, **exclusive makeup class creation (`إنشاء حصة تعويضية`) from missed or cancelled classes**, lesson notes, and a fast **QR + manual Attendance Tracking** screen that updates live attendance counters and persists changes back into the schedule.

## What Changes

- **State-Aware Class Detail Views (Replacing `ClassDetailStubScreen`)**:
  - **Upcoming / Live (`قادمة` / `جارية الآن`)**: Displays scheduled time and relative countdown/status banner, primary **Start Attendance (`بدء تسجيل الحضور`)** action, **Reschedule (`إعادة جدولة`)** dialog (date + start/end time), and **Cancel Class (`إلغاء الحصة`)** dialog (requiring/supporting an Arabic cancellation reason).
  - **Completed (`مكتملة`)**: Displays accurate attendance summary cards (Present `حاضر`, Absent `غائب`, Late `متأخر`, and attendance rate %), editable **Lesson Notes (`ملاحظات الدرس`)**, and the student roster—locked by default with an explicit **Edit Roster (`تعديل الحضور`)** toggle so completed metrics remain protected yet correctable.
  - **Missed / Cancelled (`فائتة / ملغاة`)**: Displays the missed/cancellation reason clearly and provides the **Create Makeup Class (`إنشاء حصة تعويضية`)** form/dialog (date, start/end time, optional note). Enforces the core product invariant that makeup classes (`ClassSessionType.MAKEUP`) are created **exclusively** from missed or cancelled class screens and appear immediately in the Weekly Schedule with a `تعويضية` badge.
- **Interactive Attendance Tracking Screen (`AttendanceRoute`)**:
  - Dedicated responsive RTL screen launched from Upcoming/Live classes (and accessible from Completed classes when editing).
  - Live KPI summary strip updating instantaneously for Total, Present (`حاضر`), Absent (`غائب`), and Late (`متأخر`).
  - **QR Check-In Panel**: Fast student QR check-in (supports direct QR code scan payload input / quick-scan simulation across Desktop, Android, and iOS via a clean `QrCheckIn` handler, marking the matched student `حاضر` immediately with Arabic confirmation or invalid/not-in-group error feedback).
  - **Manual Roster Check-In**: Searchable student list where each student row offers one-tap segmented toggles (`حاضر`, `غائب`, `متأخر`), bulk "Mark All Present" (`تحضير الكل`), and **Finish & Save Class (`إنهاء الحصة وحفظ الحضور`)** transitioning the class to `COMPLETED` (`مكتملة`).
- **Reactive Schedule Synchronization**:
  - Extend `ScheduleRepository` with mutation operations (`startClass`, `rescheduleClass`, `cancelClass`, `completeClass`, `updateLessonNotes`, `createMakeupClass`, `markAttendance`, `markAllPresent`, `checkInByQrCode`) backed by `StateFlow` so `ScheduleViewModel` and Desktop's `LiveClassPill` update automatically when a class is rescheduled, cancelled, completed, or given a makeup class.

### Scope Across Targets

- **In Scope**:
  - `commonMain`: Attendance domain models (`AttendanceStatus`, `StudentAttendanceEntry`, `AttendanceSummary`), extended `ScheduleRepository` & seeded student rosters per class, `ClassDetailViewModel`, `AttendanceViewModel`, responsive RTL `ClassDetailScreen` (Upcoming/Live, Completed, Missed/Cancelled views + Reschedule/Cancel/Makeup dialogs), `AttendanceScreen` (live KPI strip, QR check-in panel, searchable manual roster), `AttendanceRoute(classId)`, reactive `ScheduleViewModel` observation of repository updates, and Koin registrations.
  - `commonTest`: Unit tests verifying QR check-in (valid, duplicate, unknown code), manual status toggles & live counter math, completing a class & locking/editing metrics, rescheduling & cancelling with reason, and verifying makeup class creation succeeds for `MISSED`/`CANCELLED` classes while being rejected for `UPCOMING`/`LIVE`/`COMPLETED` classes.
  - `androidMain`, `iosMain`, `jvmMain`: Shared responsive Compose UI adapting cleanly at the `840.dp` Desktop/Mobile breakpoint across all platforms.
- **Out of Scope**:
  - Native camera hardware QR frame capture library integration (CameraX / AVFoundation bridge will plug cleanly into the `onQrCodeScanned(code: String)` entry point without changing Attendance ViewModel/UI).
  - Groups Directory & Add/Edit Group forms (Issues #5–#6), Students Directory & Add Student QR card creation (Issue #7), and Standalone Add Exceptional Class form (Issue #8).

## Capabilities

### New Capabilities
- `class-lifecycle`: State-specific class detail workflows for Upcoming/Live (start attendance, reschedule, cancel), Completed (locked/editable attendance summary and lesson notes), and Missed/Cancelled (reason display and exclusive makeup class creation).
- `attendance-tracking`: Real-time student attendance check-in via QR code lookup and manual status toggles (`حاضر`, `غائب`, `متأخر`) with live counters, roster search, and completion flow.

### Modified Capabilities
<!-- None — `weekly-schedule` requirements remain intact while benefiting reactively from repository updates. -->

## Impact

- **Modified files**: `domain/model/ScheduleModels.kt`, `data/repository/ScheduleRepository.kt`, `ui/schedule/ScheduleViewModel.kt`, `navigation/Routes.kt`, `ui/shell/MoallemShell.kt`, and `di/AppModule.kt`.
- **Removed files**: `ui/schedule/ClassDetailStubScreen.kt` (replaced by full `ui/classdetail/ClassDetailScreen.kt`).
- **New files**: `domain/model/AttendanceModels.kt`, `ui/classdetail/ClassDetailViewModel.kt`, `ui/classdetail/ClassDetailScreen.kt`, `ui/attendance/AttendanceViewModel.kt`, `ui/attendance/AttendanceScreen.kt`, and `commonTest/ClassLifecycleAndAttendanceTest.kt`.
- **Dependencies**: No new Gradle dependencies required.
