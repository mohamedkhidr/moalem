# Design: Students Directory & Add Student (Dynamic Group Filtering + Live QR)

## Context
See `proposal.md` and `specs/students-directory/spec.md`. Builds on `GroupsRepository` (Issues #5–#6) and creates `StudentsRepository` which Issue #9 (Payments) will also consume directly.

## Goals / Non-Goals
**Goals:** Shared `StudentsRepository` with `StateFlow<List<StudentRecord>>`, reactive `StudentsViewModel`, dynamic grade-to-group `AddStudentViewModel`, deterministic visual QR matrix Canvas (`StudentQrCard`) without external barcode dependencies, and full unit tests.
**Non-Goals:** Camera scanning (already handled via `AttendanceViewModel` QR payload) or printing/PDF export.

## Decisions
- `StudentsRepository`: holds `StateFlow<List<StudentRecord>>` seeded across `grp-1a`..`grp-3b` with realistic Arabic names, phones, parent phones, `MOALLEM-STU-xxx` QR codes, and `PAID`/`PENDING`/`OVERDUE` statuses. Exposes `addStudent(...)` (also incrementing group student count via `GroupsRepository` or computing dynamically) and `markAsPaid(studentId, receiptDateLabel)` for Issue #9.
- `AddStudentViewModel`: initializes `availableGroups = groupsRepository.groupsByGrade(grade)` and auto-selects `availableGroups.firstOrNull()`; calling `onGradeChange(newGrade)` immediately recomputes `availableGroups` and resets `selectedGroup` to the first group of `newGrade`.
- `StudentQrCard`: draws a crisp deterministic 13x13 QR-style finder + hashed data matrix using Compose `Canvas` from `qrCode.hashCode()` so it renders identically offline on Android, iOS, and Desktop in both Dark and Light themes!
- Navigation: `@Serializable data object AddStudentRoute` added to `Routes.kt` and wired in `MoallemShell.kt`.

## Risks / Trade-offs
- **[Risk] Creating a student for a grade with zero groups** → Mitigation: Show a clear Arabic empty notice in the group selector and block submit with an informative error until a group exists.
