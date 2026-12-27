# teacher-settings Specification

## Purpose

Defines the teacher Settings screen including teacher profile display, immediate Dark/Light appearance switching persisted under `moallem_theme`, notification and QR attendance preference toggles, and sign-out.

## Requirements

### Requirement: Theme toggle synced with persisted preference
The Settings screen SHALL provide a Dark/Light appearance toggle that immediately updates the entire application's theme and persists the selection under `moallem_theme` across application restarts.

#### Scenario: Toggling appearance from Dark to Light in Settings
- **GIVEN** the application is running in Dark mode
- **WHEN** the teacher toggles appearance to Light mode inside Settings
- **THEN** the entire application immediately re-renders in Light mode and persists `"light"` under `moallem_theme`

### Requirement: Teacher profile, notification, and QR preferences
The Settings screen SHALL display the active teacher profile (`أ. كريم المنصور • رياضيات` or registered teacher details) alongside toggleable preferences for class reminders, overdue payment alerts, and QR check-in feedback, plus a Sign Out action.

#### Scenario: Updating notification and QR preferences
- **GIVEN** the teacher is viewing Settings
- **WHEN** the teacher toggles class reminders, overdue payment alerts, or QR sound feedback
- **THEN** each preference updates immediately in state and remains accessible alongside the Sign Out action
