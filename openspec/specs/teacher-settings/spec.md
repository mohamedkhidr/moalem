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
The Settings screen SHALL provide editable teacher profile fields (`الاسم`, `المادة الأساسية`, `رقم الهاتف`), session defaults (`المدة الافتراضية للحصة` and `العملة`), toggleable preferences for class reminders, overdue payment alerts, and QR check-in feedback, a Save Changes action with confirmation banner, and a Sign Out action.

#### Scenario: Updating profile, session defaults, and notification preferences
- **GIVEN** the teacher is viewing Settings
- **WHEN** the teacher edits their profile, chooses default session duration or currency, toggles reminders/alerts, and clicks Save Changes
- **THEN** the updated teacher identity persists in session state, updates the shell badge immediately, and displays a confirmation banner alongside the Sign Out action

### Requirement: Persisted in-app language preference
The Settings screen SHALL provide a Language preference selector (`العربية` default RTL / `English` LTR) persisted under `moallem_language` that updates the active locale and layout direction immediately without losing the current screen.

#### Scenario: Switching language between Arabic and English
- **GIVEN** the application is running in Arabic (RTL)
- **WHEN** the teacher selects English inside Settings
- **THEN** `"en"` is persisted under `moallem_language`, Compose Multiplatform string resources re-resolve in English, and the root layout direction switches to LTR immediately
