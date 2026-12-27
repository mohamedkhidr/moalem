# app-shell Specification

## Purpose

Defines the responsive top-level navigation shell that hosts Moallem's primary sections across wide Desktop viewports and compact Mobile viewports, including the live class status pill, teacher identity badge, and theme toggle access.

## Requirements

### Requirement: Desktop top navigation shell
When the viewport width is wide (840 dp or greater), the application SHALL display a top navigation bar containing the `مُعلّم` brand mark, five top-level tabs (`الجدول والحصص`, `المجموعات`, `الطلاب`, `المالية`, `الإحصائيات`), a live class indicator pill, a theme toggle control, and the teacher badge (`أ. كريم المنصور • رياضيات`).

#### Scenario: Desktop window renders full top navigation bar
- **GIVEN** the application runs in a viewport at least 840 dp wide
- **WHEN** the main shell is displayed
- **THEN** the top navigation bar shows all five Arabic tabs (`الجدول والحصص`, `المجموعات`, `الطلاب`, `المالية`, `الإحصائيات`), the live class indicator pill, the theme toggle, and the teacher badge (`أ. كريم المنصور • رياضيات`), and no bottom navigation bar is shown

#### Scenario: Switching sections on Desktop
- **GIVEN** the Desktop top navigation bar is visible with `الجدول والحصص` active
- **WHEN** the user clicks `المجموعات` and then `الإحصائيات`
- **THEN** the active tab indicator updates immediately and the content area displays the corresponding Arabic destination screen without stacking duplicate back-stack entries

### Requirement: Mobile bottom navigation shell with content clearance
When the viewport width is compact (less than 840 dp), the application SHALL display a compact top header and a fixed bottom navigation bar with four primary items (`الرئيسية`, `المجموعات`, `الطلاب`, `المالية`), reserving sufficient bottom padding so scrollable content is never obscured behind the bottom bar.

#### Scenario: Mobile device renders bottom navigation bar
- **GIVEN** the application runs in a compact viewport narrower than 840 dp
- **WHEN** the main shell is displayed
- **THEN** the fixed bottom navigation bar shows `الرئيسية`, `المجموعات`, `الطلاب`, and `المالية`, and the active screen content has bottom clearance above the bar

#### Scenario: Accessing Statistics and Settings from compact layout
- **GIVEN** the application is in compact Mobile layout
- **WHEN** the user activates the Statistics or Settings action from the compact top header
- **THEN** the shell navigates cleanly to the requested Arabic destination and allows returning to the primary bottom tabs

### Requirement: Seamless responsive transition on viewport resize
The navigation shell SHALL preserve the active destination and theme state when the viewport crosses the 840 dp breakpoint between compact Mobile layout and wide Desktop layout.

#### Scenario: Resizing a Desktop window across the breakpoint
- **GIVEN** the user is viewing `الطلاب` in a wide Desktop window
- **WHEN** the window is resized below 840 dp and then widened back above 840 dp
- **THEN** the shell switches smoothly between the top tab bar and the bottom navigation bar while staying on `الطلاب` and keeping the current theme active

### Requirement: Clean top-level routing across all core sections
The shell SHALL route cleanly between all top-level destinations (`الجدول والحصص` / `الرئيسية`, `المجموعات`, `الطلاب`, `المالية`, `الإحصائيات`, and `الإعدادات`), highlighting the active tab and preserving navigation state across tab switches.

#### Scenario: Navigating between all primary destinations
- **GIVEN** the application starts on the default Weekly Schedule destination (`الجدول والحصص` / `الرئيسية`)
- **WHEN** the user switches through `المجموعات`, `الطلاب`, `المالية`, and back to `الجدول والحصص`
- **THEN** each destination renders its corresponding Arabic view cleanly without crashes or stale tab highlights
