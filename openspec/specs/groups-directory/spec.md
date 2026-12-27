# groups-directory Specification

## Purpose

Defines the Study Groups Directory with grade filtering matching the home schedule and the Group Details view offering 1:1 class status filtering parity, enrolled student listing, and group financial metrics.

## Requirements

### Requirement: Groups directory with home-matching grade filters
The Groups Directory SHALL display study groups with grade filter chips matching the home schedule (`الكل`, `الأول الثانوي`, `الثاني الثانوي`, `الثالث الثانوي`), showing each group's title, grade accent bar, Arabic schedule summary, enrolled student count, and monthly fee.

#### Scenario: Filtering groups by secondary grade
- **GIVEN** the teacher opens the Groups Directory containing groups across all three secondary grades
- **WHEN** the teacher selects the `الأول الثانوي` grade filter chip
- **THEN** only First Secondary groups are displayed, each showing its blue accent bar (`#2563EB`), schedule summary, student count, and monthly fee

### Requirement: Group details with 1:1 home schedule filter and class state parity
The Group Details screen SHALL apply the exact same class status filters (`الكل`, `قادمة`, `مكتملة`, `فائتة / ملغاة`) and interactive class state cards as the home Weekly Schedule, navigating to the corresponding Class State / Attendance screen when any class card is clicked.

#### Scenario: Filtering group classes by missed or cancelled status
- **GIVEN** a group has upcoming, completed, and missed or cancelled class sessions
- **WHEN** the teacher selects `فائتة / ملغاة` inside Group Details
- **THEN** only that group's missed and cancelled class sessions render, and clicking a card opens its Missed/Cancelled Class Detail view

### Requirement: Group enrolled students and financial summary tabs
Group Details SHALL provide sections/tabs for Group Schedule/Classes (`الحصص والجدول`), Enrolled Students (`الطلاب المسجلون`), and Group Financial Summary (`الملخص المالي`) displaying expected, collected, and pending monthly subscription totals.

#### Scenario: Switching between Group Details tabs
- **GIVEN** the teacher is viewing a group's details
- **WHEN** the teacher switches from `الحصص والجدول` to `الطلاب المسجلون` and then to `الملخص المالي`
- **THEN** the enrolled students roster and the group's monthly fee and revenue summary render accurately in strict RTL Arabic layout
