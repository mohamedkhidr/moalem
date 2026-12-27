# user-auth Specification

## Purpose

Defines teacher login, registration, Arabic form validation with accessible error states, local session persistence, redirect into the Weekly Schedule Dashboard, and sign-out behavior across Android, iOS, and Desktop.

## Requirements

### Requirement: Login and registration mode switching
The Authentication screen SHALL allow teachers to switch seamlessly between Login (`تسجيل الدخول`) and Registration (`إنشاء حساب جديد`) modes in strict RTL Arabic layout across Desktop and Mobile viewports, clearing unrelated form errors on mode switch.

#### Scenario: Switching from Login to Registration mode
- **GIVEN** the user is viewing the Login form on the Authentication screen
- **WHEN** the user selects the Registration tab (`إنشاء حساب جديد`)
- **THEN** the form displays teacher name, subject, phone/email identifier, password, and confirm password fields and resets prior validation error banners

### Requirement: Phone or email login with Arabic validation
The Login flow SHALL accept either a valid phone number or a valid email address together with a password of at least 6 characters, displaying clear Arabic inline validation messages with accessible error styling whenever inputs are invalid.

#### Scenario: Submitting empty or malformed login credentials
- **GIVEN** the user is on the Login form
- **WHEN** the user submits an empty identifier, a malformed email/phone, or a password shorter than 6 characters
- **THEN** submission is blocked and field-level Arabic error messages render with accessible WCAG AA error styling in both Dark and Light modes

#### Scenario: Successful teacher login
- **GIVEN** the user enters a valid phone number or email and a valid password
- **WHEN** the user submits the Login form
- **THEN** the authenticated session is persisted and the application navigates directly to the Weekly Schedule Dashboard with the Authentication screen removed from the back stack

### Requirement: Teacher registration with Arabic validation
The Registration flow SHALL require a teacher full name, teaching subject, valid phone number or email, password of at least 6 characters, and a matching password confirmation, persisting the newly created teacher profile and authenticated session on success.

#### Scenario: Submitting mismatched confirmation password during registration
- **GIVEN** the user is on the Registration form and enters a valid name, subject, identifier, and password
- **WHEN** the confirmation password does not match the password and the user submits
- **THEN** registration is blocked and an Arabic mismatch error message is displayed beneath the confirmation field

#### Scenario: Successful teacher registration
- **GIVEN** the user enters valid teacher name, subject, phone/email, password, and matching confirmation password
- **WHEN** the user submits the Registration form
- **THEN** the teacher profile and authenticated session are persisted, the Weekly Schedule Dashboard opens immediately, and the teacher badge reflects the registered teacher's name and subject

### Requirement: Session persistence and sign-out
The application SHALL persist authentication state across restarts and allow signed-in teachers to sign out from Settings, clearing the active session and returning directly to the Authentication screen without repeating Onboarding.

#### Scenario: Signed-in teacher signs out from Settings
- **GIVEN** an authenticated teacher is viewing Settings inside the main shell
- **WHEN** the teacher activates Sign Out (`تسجيل الخروج`)
- **THEN** the persisted authentication session is cleared, onboarding completion remains preserved, and the application navigates to the Authentication screen
