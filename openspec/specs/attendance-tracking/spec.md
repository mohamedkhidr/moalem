# attendance-tracking Specification

## Purpose

Defines fast live student attendance check-in via QR code lookup and manual status toggles with instant attendance metric updates, roster search, and class completion across Desktop and Mobile viewports.

## Requirements

### Requirement: Manual attendance toggles with live counter updates
The Attendance view SHALL display every student enrolled in the class with one-tap status toggles for Present (`حاضر`), Absent (`غائب`), and Late (`متأخر`), updating the live Present, Absent, and Late summary counters immediately on every change.

#### Scenario: Marking students present, absent, and late manually
- **GIVEN** the teacher opens the Attendance view for a Live or Upcoming class
- **WHEN** the teacher toggles one student to Present (`حاضر`), another to Late (`متأخر`), and another to Absent (`غائب`)
- **THEN** each student row reflects its selected status immediately and the live KPI counters match the exact counts of Present, Absent, and Late students

#### Scenario: Bulk marking all students present
- **GIVEN** the Attendance view has students not yet marked present
- **WHEN** the teacher activates Mark All Present (`تحضير الكل`)
- **THEN** every student in the class roster is marked Present (`حاضر`) and the Present counter equals the total student count

### Requirement: QR code student check-in
The Attendance view SHALL support checking students in via QR code input or scanner payload, immediately marking the matching enrolled student as Present (`حاضر`) with clear Arabic confirmation, or displaying an accessible Arabic error message when the code does not match any student in the class.

#### Scenario: Checking in an enrolled student by QR code
- **GIVEN** a student with QR code `MOALLEM-STU-101` is enrolled in the active class and currently marked Absent
- **WHEN** the teacher scans or submits `MOALLEM-STU-101` in the QR check-in panel
- **THEN** that student is immediately marked Present (`حاضر`), the live Present counter increments by 1, and an Arabic confirmation message displays the student's name

#### Scenario: Submitting an unrecognized QR code
- **GIVEN** the teacher is in the Attendance view
- **WHEN** an invalid or non-enrolled QR code is scanned or submitted
- **THEN** no student status changes and an accessible Arabic error message explains that the student code was not found in this group

### Requirement: Roster search and finalizing attendance
The Attendance view SHALL allow filtering the student roster by name or code in real time and finalizing the session (`إنهاء الحصة وحفظ الحضور`), transitioning the class to Completed (`مكتملة`) with persisted attendance metrics.

#### Scenario: Finalizing attendance completes the class
- **GIVEN** the teacher has marked attendance for students in a Live class
- **WHEN** the teacher activates Finish & Save Class (`إنهاء الحصة وحفظ الحضور`)
- **THEN** the class transitions to Completed (`مكتملة`), its recorded Present, Absent, and Late totals are preserved, and the teacher is returned to the Completed class detail summary
