# statistics-dashboard Specification

## Purpose

Defines the live teacher Statistics Dashboard presenting attendance rate trends, revenue breakdown by grade and group, and class completion versus missed/cancelled metrics in both Dark and Light themes.

## Requirements

### Requirement: Attendance trends and class completion metrics
The Statistics Dashboard SHALL compute and display overall attendance rate, per-grade attendance trend bars, and class completion versus missed/cancelled counts derived live from recorded sessions and rosters.

#### Scenario: Viewing live attendance and completion metrics
- **GIVEN** the application has completed, upcoming, live, missed, and cancelled classes with attendance records
- **WHEN** the teacher opens the Statistics Dashboard in Dark or Light mode
- **THEN** KPI summary cards, per-grade attendance trend bars, and completion versus missed/cancelled metrics render accurately with accessible contrast

### Requirement: Revenue breakdown by grade and group
The Statistics Dashboard SHALL display collected and expected monthly revenue broken down by secondary grade and by study group using each grade's official accent color.

#### Scenario: Viewing revenue breakdown after a payment is recorded
- **GIVEN** the teacher records a student payment in the Payments screen
- **WHEN** the teacher opens the Statistics Dashboard
- **THEN** the overall collected revenue KPI and the student's grade/group revenue bars reflect the newly recorded payment immediately
