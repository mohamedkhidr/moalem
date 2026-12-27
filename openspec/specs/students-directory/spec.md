# students-directory Specification

## Purpose

Defines the searchable, multi-filter Students Directory with quick QR code display and the Add Student creation flow featuring dynamic group filtering by grade and a real-time Student QR Card preview.

## Requirements

### Requirement: Searchable and filterable students directory
The Students Directory SHALL allow teachers to search students by name, phone, or QR code and filter by grade, group, and payment status (`الكل`, `مدفوع`, `متأخر`, `معلق`), with one-tap access to each student's QR card.

#### Scenario: Filtering students by grade and payment status
- **GIVEN** the Students Directory contains students across multiple grades and payment statuses
- **WHEN** the teacher filters by `الأول الثانوي` and `متأخر`
- **THEN** only First Secondary students with overdue payment status are shown, and clicking a student's QR button displays their Student QR Card

### Requirement: Dynamic group filtering by grade during student creation
In the Add Student form, changing the Grade (`الصف الدراسي`) selector SHALL immediately filter the Group (`تحديد المجموعة`) selector to groups belonging to that grade, displaying each group's schedule and monthly fee.

#### Scenario: Switching grade updates available groups and monthly fee
- **GIVEN** the teacher is on the Add Student screen with `الأول الثانوي` selected
- **WHEN** the teacher changes Grade to `الثالث الثانوي`
- **THEN** the Group selector immediately updates to show only Third Secondary groups with their schedule summaries and auto-updates the monthly fee

### Requirement: Live Student QR Card preview during creation
The Add Student screen SHALL display a live Student QR Card preview that updates in real time as the student name, grade, and selected group change, showing the student name, grade accent, group schedule, QR code, and auto-calculated monthly fee.

#### Scenario: Entering student details updates QR preview in real time
- **GIVEN** the teacher opens the Add Student screen
- **WHEN** the teacher types a student's name and chooses a grade and group
- **THEN** the live QR Card preview immediately displays the entered name, chosen grade, group schedule, generated QR code, and group's monthly fee, and submitting saves the new student to the directory
