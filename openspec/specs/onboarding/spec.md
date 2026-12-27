# onboarding Specification

## Purpose

Defines the first-run Splash screen routing and multi-step RTL Arabic onboarding showcase that introduces teachers to Moallem's schedule management, QR attendance, and financial tracking before authentication.

## Requirements

### Requirement: Splash screen brand presentation and startup routing
The application SHALL display a Splash screen with the `مُعلّم` brand mark, an Arabic tagline, and a responsive layout across Desktop and Mobile, and SHALL route users based on persisted first-run and authentication state via automatic redirection or an explicit continue action.

#### Scenario: First-time user launches the application
- **GIVEN** the user has neither completed onboarding nor signed in
- **WHEN** the Splash screen finishes its startup delay or the user activates the continue action
- **THEN** the application navigates to the Onboarding flow and removes Splash from the back stack

#### Scenario: Onboarded unauthenticated user launches the application
- **GIVEN** the user has previously completed onboarding but is currently signed out
- **WHEN** the Splash screen finishes its startup delay or the user activates the continue action
- **THEN** the application navigates directly to the Authentication screen without showing Onboarding again

#### Scenario: Returning authenticated user launches the application
- **GIVEN** the user has a valid persisted authenticated session
- **WHEN** the application starts
- **THEN** the user proceeds directly to the Weekly Schedule Dashboard without being shown Onboarding or Authentication

### Requirement: Three-step RTL onboarding carousel
The onboarding flow SHALL present three RTL Arabic steps highlighting weekly schedule management, QR attendance tracking, and financial tracking, allowing users to step forward, step backward, skip directly to authentication, or complete the final step.

#### Scenario: Stepping through all three onboarding slides
- **GIVEN** a first-time user is on step 1 of Onboarding (`إدارة الجدول والحصص`)
- **WHEN** the user activates Next (`التالي`) twice to visit step 2 (`تسجيل الحضور بـ QR`) and step 3 (`متابعة المالية والاشتراكات`) and then activates Start (`ابدأ الآن`)
- **THEN** onboarding completion is persisted and the user navigates to the Authentication screen

#### Scenario: Navigating backward during onboarding
- **GIVEN** the user is on step 2 or step 3 of Onboarding
- **WHEN** the user activates Back (`السابق`)
- **THEN** the stepper moves to the previous slide and updates the active progress indicator accordingly

#### Scenario: Skipping onboarding
- **GIVEN** a first-time user is on step 1 or step 2 of Onboarding
- **WHEN** the user activates Skip (`تخطي`)
- **THEN** onboarding completion is persisted and the user navigates immediately to the Authentication screen

### Requirement: Responsive dark and light onboarding presentation
The Splash and Onboarding screens SHALL adapt cleanly to wide Desktop viewports (840 dp or greater) and compact Mobile viewports (less than 840 dp) while respecting strict RTL Arabic direction and the active Dark or Light theme tokens.

#### Scenario: Wide desktop viewport displays split onboarding layout
- **GIVEN** the application runs in a viewport at least 840 dp wide
- **WHEN** the Onboarding screen is displayed in either Dark or Light mode
- **THEN** the visual feature highlight panel and step controls appear side by side in RTL order with WCAG AA contrast and no clipping
