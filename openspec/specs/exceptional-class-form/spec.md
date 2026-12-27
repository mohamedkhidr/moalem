# exceptional-class-form Specification

## Purpose

Defines the standalone Add Exceptional Class form strictly scoped to exceptional sessions with grade-filtered group selection, date and time inputs, and immediate publication to the Weekly Schedule.

## Requirements

### Requirement: Standalone Add Class form restricted strictly to exceptional classes
The standalone Add Class form SHALL display a fixed indicator that the session type is Exceptional (`استثنائية`) and SHALL NOT offer Scheduled (`مجدولة`) or Makeup (`تعويضية`) class type options.

#### Scenario: Opening the standalone Add Class form
- **GIVEN** the teacher opens Add Exceptional Class from the Weekly Schedule
- **WHEN** the form renders
- **THEN** a fixed `استثنائية` (Exceptional) indicator is shown and no `مجدولة` or `تعويضية` type selectors appear

### Requirement: Creating an exceptional class adds it to the weekly schedule
Submitting the Add Exceptional Class form with a selected grade, matching group, date, start time, duration, and optional note SHALL immediately add an Upcoming session with the `استثنائية` badge on the selected date in the Weekly Schedule.

#### Scenario: Saving an exceptional review class
- **GIVEN** the teacher selects a grade, a matching group for that grade, a target date, a time/duration, and an optional topic note
- **WHEN** the teacher submits the form
- **THEN** a new Upcoming session with type `استثنائية` appears on that date in the Weekly Schedule with the chosen group and topic note
