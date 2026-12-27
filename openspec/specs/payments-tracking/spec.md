# payments-tracking Specification

## Purpose

Defines monthly financial tracking with collected, pending, and overdue revenue KPIs, multi-criteria filtering, and one-tap payment recording with immediate receipt and KPI updates.

## Requirements

### Requirement: Monthly revenue KPI summary cards
The Payments screen SHALL display monthly financial summary KPI cards for Collected (`المحصّل`), Pending (`المعلق`), and Overdue (`المتأخر`) amounts computed accurately from student subscriptions.

#### Scenario: Viewing monthly payment totals
- **GIVEN** the teacher opens the Payments screen with paid, pending, and overdue students
- **WHEN** the screen renders in Dark or Light mode
- **THEN** the Collected, Pending, and Overdue summary cards match the exact EGP sum of students in each payment status

### Requirement: Multi-criteria payment filtering
The Payments screen SHALL allow filtering student payment records by month, grade (`الكل`, `الأول الثانوي`, `الثاني الثانوي`, `الثالث الثانوي`), group, and payment status (`الكل`, `مدفوع`, `متأخر`, `معلق`).

#### Scenario: Narrowing payments by grade and overdue status
- **GIVEN** the teacher is on the Payments screen
- **WHEN** the teacher filters by `الثالث الثانوي` and `متأخر`
- **THEN** only overdue Third Secondary student payment rows remain visible

### Requirement: One-tap Mark as Paid with immediate KPI and receipt update
Each non-paid student row SHALL provide a one-tap Mark as Paid (`تسجيل الدفع`) action that immediately updates the student's status to Paid (`مدفوع`), displays a receipt timestamp, and recalculates the Collected, Pending, and Overdue KPI totals.

#### Scenario: Recording payment for an overdue student
- **GIVEN** an overdue student owes 500 EGP
- **WHEN** the teacher taps Mark as Paid (`تسجيل الدفع`) on that student row
- **THEN** the student row immediately changes to Paid (`مدفوع`) with a receipt label, the Collected KPI increases by 500 EGP, and the Overdue KPI decreases by 500 EGP
