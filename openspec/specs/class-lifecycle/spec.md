# class-lifecycle Specification

## Purpose

Defines the state-specific teacher workflows for Upcoming/Live, Completed, and Missed/Cancelled class sessions, including rescheduling, cancellation, lesson notes, locked/editable attendance summaries, and exclusive makeup class creation.

## Requirements

### Requirement: Upcoming and live class state actions
When viewing an Upcoming (`قادمة`) or Live (`جارية الآن`) class session, the application SHALL display the scheduled date, time, and status/countdown information alongside actions to start attendance (`بدء تسجيل الحضور`), reschedule the class (`إعادة جدولة`), or cancel the class (`إلغاء الحصة`).

#### Scenario: Starting attendance from an upcoming class
- **GIVEN** the teacher opens an Upcoming (`قادمة`) class session
- **WHEN** the teacher activates Start Attendance (`بدء تسجيل الحضور`)
- **THEN** the session transitions to Live (`جارية الآن`) and opens the Attendance Tracking view for that class

#### Scenario: Rescheduling an upcoming class
- **GIVEN** the teacher opens an Upcoming (`قادمة`) class session
- **WHEN** the teacher opens Reschedule (`إعادة جدولة`), chooses a new date and time slot, and confirms
- **THEN** the class date and time update immediately in both the detail screen and the Weekly Schedule

#### Scenario: Cancelling an upcoming class with a reason
- **GIVEN** the teacher opens an Upcoming (`قادمة`) class session
- **WHEN** the teacher opens Cancel Class (`إلغاء الحصة`), enters a cancellation reason, and confirms
- **THEN** the class status changes to Cancelled (`ملغاة`), stores the cancellation reason, and displays the Missed/Cancelled class state view

### Requirement: Completed class attendance summary and lesson notes
When viewing a Completed (`مكتملة`) class session, the application SHALL display accurate Present (`حاضر`), Absent (`غائب`), and Late (`متأخر`) attendance counts, an attendance percentage summary, lesson notes, and the student roster locked by default with an explicit option to unlock or edit attendance.

#### Scenario: Viewing locked attendance metrics on a completed class
- **GIVEN** a class has been completed with recorded present, absent, and late students
- **WHEN** the teacher opens that Completed (`مكتملة`) class
- **THEN** the summary cards display exact Present, Absent, and Late totals matching the student roster, and roster toggles are locked until the teacher explicitly activates Edit Roster (`تعديل الحضور`)

#### Scenario: Saving lesson notes on a completed class
- **GIVEN** the teacher is viewing a Completed (`مكتملة`) class
- **WHEN** the teacher updates the lesson notes field and saves
- **THEN** the updated notes persist on the class session and remain visible on subsequent visits

### Requirement: Missed or cancelled class view with exclusive makeup creation
When viewing a Missed (`فائتة`) or Cancelled (`ملغاة`) class session, the application SHALL display the reason the class did not occur and provide the Create Makeup Class (`إنشاء حصة تعويضية`) action, and SHALL restrict makeup class creation exclusively to Missed or Cancelled class sessions.

#### Scenario: Creating a makeup class from a missed or cancelled session
- **GIVEN** the teacher opens a Missed (`فائتة`) or Cancelled (`ملغاة`) class session
- **WHEN** the teacher activates Create Makeup Class (`إنشاء حصة تعويضية`), enters a valid date and time slot, and submits
- **THEN** a new Upcoming class session with the `تعويضية` (makeup) type badge is added to the schedule on the chosen date and linked to the originating session

#### Scenario: Makeup creation unavailable on non-missed classes
- **GIVEN** the teacher opens an Upcoming (`قادمة`), Live (`جارية الآن`), or Completed (`مكتملة`) class session
- **WHEN** the class detail screen renders
- **THEN** no Create Makeup Class (`إنشاء حصة تعويضية`) action is offered and programmatic attempts to create a makeup class from that session are rejected
