# group-management-form Specification

## Purpose

Defines the Add and Edit Study Group form behavior, enforcing an optional group name, full Saturday-to-Friday day selection including Friday, time/duration/fee validation, and strict exclusion of room and max capacity fields.

## Requirements

### Requirement: Optional group name with automatic fallback label
The Add and Edit Group form SHALL treat Group Name (`اسم المجموعة`) as optional and allow submission when the name field is left blank, generating a readable Arabic fallback label from the selected grade and days.

#### Scenario: Creating a group with an empty name
- **GIVEN** the teacher opens the Add Group form and leaves Group Name empty
- **WHEN** the teacher selects a grade, at least one day, a valid time/duration, and a valid monthly fee and submits
- **THEN** the group is created successfully and displayed with an automatic Arabic label derived from its grade and schedule days

### Requirement: Saturday-to-Friday day selection including Friday
The Add and Edit Group form SHALL present all seven days of the week in RTL order from Saturday (`السبت`) through Friday (`الجمعة`), allowing Friday (`الجمعة`) to be selected and persisted alongside any other days.

#### Scenario: Creating a group scheduled on Friday
- **GIVEN** the teacher opens the Add Group form
- **WHEN** the teacher selects Friday (`الجمعة`) as one of the class days and submits valid time and fee fields
- **THEN** the saved group includes Friday (`الجمعة`) in its persisted days and schedule summary

### Requirement: Exclusion of Room and Max Capacity fields
The Add and Edit Group form and its validation schema SHALL NOT include a Room/Hall (`القاعة`) field or a Max Capacity (`السعة القصوى`) field.

#### Scenario: Submitting group form without room or capacity inputs
- **GIVEN** the teacher opens either Add Group or Edit Group
- **WHEN** the form renders and is submitted with grade, days, time, duration, and monthly fee
- **THEN** no Room/Hall or Max Capacity inputs appear or are required for submission

### Requirement: Editing an existing group and validating required inputs
Opening the form for an existing group SHALL pre-populate its current values, validate that at least one day and a positive monthly fee are provided in clear Arabic error messages, and persist updates immediately to the Groups Directory and Group Details.

#### Scenario: Editing monthly fee and days of an existing group
- **GIVEN** the teacher opens Edit Group from Group Details for an existing group
- **WHEN** the teacher updates the monthly fee and selected days and saves
- **THEN** the updated group immediately reflects the new fee and schedule across Groups Directory and Group Details
