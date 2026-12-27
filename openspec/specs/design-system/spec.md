# design-system Specification

## Purpose

Defines the visual foundation, strict right-to-left Arabic presentation, dark-first and light color palettes, Arabic typography, reusable dropdown control, and persistent theme preference behavior shared across all platforms of Moallem.

## Requirements

### Requirement: Strict RTL Arabic layout
The application SHALL render its entire user interface in right-to-left (RTL) reading direction with Arabic branding across Android, iOS, and Desktop regardless of the host device's default system locale.

#### Scenario: Application launches on an LTR host device
- **GIVEN** the user's device or operating system is configured with an English left-to-right locale
- **WHEN** the application starts
- **THEN** the root layout direction is right-to-left and navigation bars, text alignment, and icons mirror appropriately for Arabic reading order

### Requirement: Dark-first default theme with persisted preference
The application SHALL default to Dark mode on first launch and persist user theme selection under the `moallem_theme` preference key so that `"light"` overrides the default Dark mode without any visible theme flash on subsequent launches.

#### Scenario: First launch with no saved theme preference
- **GIVEN** no value is stored for `moallem_theme`
- **WHEN** the application opens
- **THEN** the initial rendered frame uses the Dark theme without flashing the Light theme first

#### Scenario: Switching to Light mode and relaunching
- **GIVEN** the application is currently displaying Dark mode
- **WHEN** the user toggles the theme to Light mode and restarts the application
- **THEN** the value `"light"` is persisted under `moallem_theme` and the application boots directly into Light mode on the first frame

#### Scenario: Switching back to Dark mode
- **GIVEN** `moallem_theme` is currently stored as `"light"`
- **WHEN** the user toggles the theme back to Dark mode
- **THEN** the interface immediately updates to Dark mode and persists `"dark"` under `moallem_theme`

### Requirement: Official dark, light, and grade accent color tokens
The design system SHALL provide the exact Moallem color palette for Dark mode, Light mode, and the three secondary grade accents, maintaining WCAG AA contrast ratios for all foreground/background text pairings in both themes.

#### Scenario: Dark mode color tokens applied
- **GIVEN** Dark mode is active
- **WHEN** screens and surfaces are rendered
- **THEN** the background uses `#0B1120`, lowest surface container uses `#111827`, low surface container uses `#1E293B`, primary accent uses `#60A5FA` with `#0B1120` on-primary text, primary text uses `#F8FAFC`, secondary text uses `#CBD5E1`, and outlines use `#94A3B8`

#### Scenario: Light mode color tokens applied
- **GIVEN** Light mode is active
- **WHEN** screens and surfaces are rendered
- **THEN** the background uses `#F7F8FA`, primary accent uses `#0037B0`, primary text uses `#0F172A`, and secondary text uses `#475569`

#### Scenario: Grade accent tokens available in both themes
- **GIVEN** either Dark or Light mode is active
- **WHEN** a component requests a secondary grade accent color
- **THEN** First Secondary (`الأول الثانوي`) resolves to `#2563EB`, Second Secondary (`الثاني الثانوي`) resolves to `#16A34A`, and Third Secondary (`الثالث الثانوي`) resolves to `#EA580C`

### Requirement: Arabic typography hierarchy
The application SHALL render headings using the `Cairo` typeface (weights 600 and 700) and body/interface copy using `IBM Plex Sans Arabic` (weights 400, 500, and 600) across all platforms without relying on external network font fetching at runtime.

#### Scenario: Offline launch renders Arabic typefaces
- **GIVEN** the device has no internet connection
- **WHEN** the application renders headings and body copy
- **THEN** headings render with bundled `Cairo` fonts and body text renders with bundled `IBM Plex Sans Arabic` fonts

### Requirement: Custom RTL dropdown selector control
The design system SHALL provide a reusable dropdown selector control that displays the selected Arabic label alongside a custom expand-more trailing indicator icon aligned for RTL layout, consistent across Desktop and Mobile.

#### Scenario: User opens and selects an option from the dropdown
- **GIVEN** a dropdown selector displays a current selection and a trailing expand-more indicator on the left side in RTL
- **WHEN** the user activates the selector and chooses another item from the menu
- **THEN** the menu closes and the selector displays the newly chosen item

### Requirement: Localized Compose Multiplatform strings and vector drawables
The application SHALL provide localized string resources (`values/strings.xml`, `values-ar/strings.xml`, `values-en/strings.xml`) and localized/RTL-aware vector drawables (`drawable/`, `drawable-ar/`) through Compose Multiplatform resources.

#### Scenario: Application renders localized resources and custom drawables
- **GIVEN** the application renders brand emblems, navigation labels, filters, and modal headers
- **WHEN** the UI composes on Android, iOS, or Desktop
- **THEN** strings resolve from Compose Multiplatform string resources and vector drawables render cleanly with RTL mirroring where appropriate

### Requirement: Adaptive modal popups and bottom sheets matching Stitch
Creation forms and review popups defined as overlays in Stitch (Add/Edit Group, Add Student, Add Exceptional Class, Student QR Export, Absent Review, and Mobile Session Quick Detail) SHALL present as centered modal dialogs on wide Desktop viewports (840 dp or greater) and bottom sheets on compact Mobile viewports (less than 840 dp).

#### Scenario: Opening a creation modal on Desktop vs Mobile
- **GIVEN** the teacher triggers Add Group, Add Student, or Add Exceptional Class
- **WHEN** the viewport is at least 840 dp wide
- **THEN** the form opens as a centered modal dialog over a dimmed scrim without replacing the underlying workspace; on viewports narrower than 840 dp it opens as a bottom sheet anchored to the bottom edge
