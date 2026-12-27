# weekly-schedule Specification

## Purpose

Defines the interactive Saturday–Friday RTL weekly and monthly schedule calendar, dynamic day-selected class list across Desktop and Mobile viewports, grade and status filtering parity, rich class cards, empty states, and class detail navigation.

## Requirements

### Requirement: Interactive Saturday-to-Friday RTL calendar
The schedule dashboard SHALL display an interactive RTL calendar whose columns run from Saturday (`السبت`) through Friday (`الجمعة`), defaulting to Monthly (`شهري`) view and supporting switching between Monthly (`شهري`), Weekly (`أسبوعي`), and Daily (`يومي`) views, navigating to previous or next periods, toggling Day-Off dates (`تعيين يوم إجازة`), and jumping back to Today (`اليوم`).

#### Scenario: Viewing the weekly calendar in RTL order
- **GIVEN** the teacher opens the Weekly Schedule Dashboard
- **WHEN** the calendar grid renders in RTL
- **THEN** the seven day columns appear in Saturday-to-Friday order (`السبت`, `الأحد`, `الإثنين`, `الثلاثاء`, `الأربعاء`, `الخميس`, `الجمعة`) and days with scheduled classes show grade-colored indicator dots

#### Scenario: Switching between Weekly and Monthly calendar modes
- **GIVEN** the teacher is viewing the Weekly calendar mode
- **WHEN** the teacher activates the Monthly (`شهري`) view toggle and navigates to the next or previous month
- **THEN** the calendar expands to show the full Saturday-to-Friday monthly grid for that month while preserving the active grade and status filters

### Requirement: Dynamic day selection updating the class list
Selecting any day on the calendar SHALL immediately update the displayed Arabic date header and the filtered list of classes for that day—shown in a side panel on wide Desktop viewports (840 dp or greater) and below the calendar on compact Mobile viewports (less than 840 dp).

#### Scenario: Selecting a day with scheduled classes on Desktop
- **GIVEN** the dashboard is open on a viewport at least 840 dp wide
- **WHEN** the teacher selects a calendar day that has scheduled classes
- **THEN** the side class list panel immediately updates its Arabic date header and renders only the matching classes for the selected day

#### Scenario: Selecting a day on Mobile
- **GIVEN** the dashboard is open on a compact viewport narrower than 840 dp
- **WHEN** the teacher taps a different day on the calendar
- **THEN** the class list below the calendar immediately updates its Arabic date header and class cards for the selected day

### Requirement: Grade and class status filter parity
The schedule dashboard SHALL provide 5-axis filtering across Grade (`الكل`, `الأول الثانوي`, `الثاني الثانوي`, `الثالث الثانوي`), cascading Group (`المجموعة` filtered by selected grade), Class Content (`شرح`, `امتحان`, `مراجعة`), Class Status (`الكل`, `قادمة`, `مكتملة`, `فائتة / ملغاة`), and Class Type (`أساسية`, `استثنائية`, `تعويضية`) that combine accurately to filter both the displayed class list and calendar day indicators.

#### Scenario: Filtering by grade and class status simultaneously
- **GIVEN** the selected day contains classes across multiple grades and statuses
- **WHEN** the teacher selects `الأول الثانوي` and `فائتة / ملغاة`
- **THEN** only First Secondary classes whose status is either missed (`فائتة`) or cancelled (`ملغاة`) are displayed

#### Scenario: Upcoming status filter includes live sessions
- **GIVEN** the selected day has both an upcoming (`قادمة`) session and a currently live (`جارية الآن`) session
- **WHEN** the teacher selects the `قادمة` status filter
- **THEN** both the upcoming and live sessions remain visible in the filtered list

### Requirement: Class cards and empty state presentation
Each class card SHALL display the group name, grade color bar, time slot, student count, and status badge (`قادمة`, `جارية الآن`, `مكتملة`, `فائتة`, `ملغاة`, and `استثنائية` for exceptional classes), and the dashboard SHALL render a clear Arabic empty state whenever no classes match the selected day or filters.

#### Scenario: Class card displays all required visual metadata
- **GIVEN** a selected day includes an exceptional upcoming class for Second Secondary
- **WHEN** the class card renders in either Dark or Light mode
- **THEN** the card displays the Second Secondary green accent bar (`#16A34A`), group name, formatted time range, student count, the `قادمة` status badge, and the `استثنائية` badge with WCAG AA contrast

#### Scenario: Selected day has no matching classes
- **GIVEN** the teacher selects a day with no scheduled classes or applies filters that exclude all classes on that day
- **WHEN** the class list updates
- **THEN** an accessible Arabic empty state message renders cleanly, and when filters are active a one-tap reset filter action is offered

### Requirement: Navigating to the class state and attendance view
Clicking any class card in the schedule list SHALL navigate to the corresponding Class State / Attendance view for that specific class session and allow returning to the schedule with the previously selected day and filters intact.

#### Scenario: Opening a class card from the schedule
- **GIVEN** the teacher views a class card for a specific session on the selected day
- **WHEN** the teacher clicks the class card
- **THEN** the application navigates to the Class State / Attendance view showing that class session's details, and navigating back returns to the schedule dashboard
