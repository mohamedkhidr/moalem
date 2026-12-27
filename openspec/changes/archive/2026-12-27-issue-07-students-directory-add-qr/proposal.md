# Proposal: Students Directory & Add Student (Dynamic Group Filtering + Live QR)

Refs #7 · Closes #7 (from `github_issues_for_ai_agents.md`)

## Why

The `الطلاب` tab currently renders a placeholder screen. Teachers need a searchable, filterable Students Directory (by grade, group, and payment status) with quick QR code access, plus an Add Student screen where changing Grade dynamically filters available groups (`groupsByGrade`) and updates a live Student QR Card Preview with auto-calculated monthly fee in real time.

## What Changes

- **Student Domain & Repository (`StudentModels.kt`, `StudentsRepository.kt`)**:
  - Add `PaymentStatus` (`PAID` `مدفوع`, `PENDING` `معلق`, `OVERDUE` `متأخر`), `StudentRecord(id, fullName, phone, parentPhone, grade, groupId, qrCode, monthlyFeeEgp, paymentStatus, lastPaidDateLabel)`.
  - Add `StudentsRepository` and seeded `InMemoryStudentsRepository` aligned with `GroupsRepository` (linking every student to real group IDs and fees, and exposing `addStudent(...)` + `markStudentPaid(...)` so Issue #9 Payments shares the exact same reactive student/payment store!).
- **Students Directory (`StudentsViewModel`, `StudentsScreen`)**:
  - Real-time search by name, phone, or QR code.
  - Filter by Grade, Group (dynamically narrowed by selected Grade), and Payment Status (`الكل`, `مدفوع`, `متأخر`, `معلق`).
  - Each student card shows name, grade badge, group name, phone, payment status badge, and a one-tap **عرض QR** button opening a crisp Student QR Card modal.
- **Add Student (`AddStudentViewModel`, `AddStudentScreen`)**:
  - Inputs: Student name, student phone, parent phone, Grade (`الصف الدراسي`), and Group (`تحديد المجموعة`) dynamically filtered via `groupsByGrade(grade)` showing schedule summary and monthly fee.
  - Live **Student QR Card Preview** updating on every keystroke and dropdown change with student name, grade accent, group name/schedule, auto-calculated monthly fee (`ج.م`), visual QR matrix pattern, and generated `MOALLEM-STU-xxx` code.
  - Arabic validation errors for missing name, phone, parent phone, or group.

### Scope Across Targets
- **In Scope**: `commonMain` models, `StudentsRepository`, `StudentsViewModel`, `AddStudentViewModel`, responsive RTL `StudentsScreen` & `AddStudentScreen`, `AddStudentRoute`, Koin DI, and `commonTest` unit tests.
- **Out of Scope**: Full monthly Payments dashboard & revenue KPIs (Issue #9 builds on `StudentsRepository`).

## Capabilities

### New Capabilities
- `students-directory`: Searchable and filterable Students Directory with quick QR card modal and Add Student flow featuring dynamic grade-to-group filtering and real-time Student QR Card preview with auto-calculated monthly fee.

### Modified Capabilities
<!-- None -->

## Impact
- **Modified files**: `navigation/Routes.kt`, `di/AppModule.kt`, `ui/shell/MoallemShell.kt`, `ui/screens/PlaceholderScreens.kt`, `data/repository/GroupsRepository.kt`.
- **New files**: `domain/model/StudentModels.kt`, `data/repository/StudentsRepository.kt`, `ui/students/StudentsViewModel.kt`, `ui/students/AddStudentViewModel.kt`, `ui/students/StudentsScreen.kt`, `ui/students/AddStudentScreen.kt`, `ui/students/StudentQrCard.kt`, and `commonTest/StudentsViewModelTest.kt`.
