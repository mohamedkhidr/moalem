# Proposal: Weekly Schedule Dashboard & Side Class List

Refs #3 · Closes #3 (from `github_issues_for_ai_agents.md`)

## Why

The main shell currently renders a static placeholder screen for `الجدول والحصص` (`SchedulePlaceholderScreen`). Teachers need the core interactive Weekly & Monthly Schedule Dashboard (Saturday–Friday, RTL) with live day selection, grade/status filter chips, rich Arabic class cards, and navigation into the Class State / Attendance view—establishing the shared class domain model and filter rules that Issues #4 (Class States & Attendance), #5 (Group Details 1:1 parity), and #8 (Add Exceptional Class) will build upon directly.

## What Changes

- **Core Schedule Domain Models & Reusable Filter Engine**:
  - Introduce `SecondaryGrade` (`الأول الثانوي`, `الثاني الثانوي`, `الثالث الثانوي` mapped to `#2563EB`, `#16A34A`, `#EA580C`), `ClassSessionStatus` (`UPCOMING` `قادمة`, `LIVE` `جارية الآن`, `COMPLETED` `مكتملة`, `MISSED` `فائتة`, `CANCELLED` `ملغاة`), `ClassSessionType` (`REGULAR`, `EXCEPTIONAL` `استثنائية`, `MAKEUP` `تعويضية`), `ClassStatusFilter` (`ALL` `الكل`, `UPCOMING` `قادمة`, `COMPLETED` `مكتملة`, `MISSED_OR_CANCELLED` `فائتة / ملغاة`), and `ClassSession`.
  - Introduce a pure `ScheduleFilterEngine` so Home Schedule (Issue #3) and Group Details (Issue #5) share identical filter matching behavior.
  - Add `kotlinx-datetime` (`0.7.1`) to `libs.versions.toml` and `composeApp/build.gradle.kts` for multiplatform calendar arithmetic across Android, iOS, and Desktop.
- **Interactive Weekly & Monthly RTL Calendar (Saturday–Friday)**:
  - Render an interactive Saturday–Friday (`السبت`–`الجمعة`) RTL calendar supporting toggleable **Weekly (`أسبوعي`)** and **Monthly (`شهري`)** views, previous/next week or month navigation, and a quick **Today (`اليوم`)** jump button.
  - Show compact grade-colored class indicator dots on calendar cells that contain matching sessions so teachers see their load at a glance.
  - Selecting any day immediately updates the selected date header and filtered class list.
- **Responsive Master-Detail Layout & Class Cards**:
  - **Desktop (`>= 840.dp`)**: Two-pane layout with the interactive calendar + filters on the main area and the dynamic **Side Class List** panel anchored alongside it showing the selected Arabic date header and class cards.
  - **Mobile (`< 840.dp`)**: Stacked vertical layout with the calendar + filter chips above and the dynamic **Below-Calendar Class List** below.
  - Each `ClassSessionCard` displays the vertical grade color accent bar, group name, grade label, formatted time range, enrolled student count, class type badge when exceptional (`استثنائية`), and status badge (`قادمة`, `جارية الآن`, `مكتملة`, `فائتة`, `ملغاة`).
  - Clean Arabic empty state renders whenever a selected day or active filter combination has zero classes, including a quick filter-reset action when filters hide existing classes.
- **Class State / Attendance Navigation Entry**:
  - Add type-safe `ClassDetailRoute(val classId: String)` to `navigation/Routes.kt` and wire clicking any class card in `ScheduleScreen` to navigate into a clean Class State / Attendance entry view (displaying full session summary and back navigation, ready for Issue #4's full attendance/state actions).
  - Connect the Desktop top bar's live class indicator pill to real schedule data (`ScheduleRepository`) so it reflects whether a live class is currently active.

### Scope Across Targets

- **In Scope**:
  - `commonMain`: `kotlinx-datetime` integration, shared schedule domain models, `ScheduleFilterEngine`, `ScheduleRepository` interface + realistic seeded offline repository covering Saturday–Friday (including an empty day and all status/type badges), `ScheduleViewModel`, reusable `ClassSessionCard`, `ScheduleFilterBar`, `RtlCalendarGrid`, responsive `ScheduleScreen`, `ClassDetailRoute` + entry screen, and Koin registration.
  - `commonTest`: Unit tests verifying Saturday–Friday week/month grid calculation, day selection state updates, grade & status filter combinations (including `فائتة / ملغاة` matching both `MISSED` and `CANCELLED`, and `قادمة` matching `UPCOMING` + `LIVE`), empty-day handling, and class lookup by ID.
  - `androidMain`, `iosMain`, `jvmMain`: Shared `kotlinx-datetime` local date resolution and responsive Desktop/Mobile rendering with zero platform-specific code duplication.
- **Out of Scope**:
  - Full interactive Attendance QR scanner, manual check-in toggles, lesson notes editing, and Create Makeup Class form (Issue #4).
  - Groups Directory, Group Details, and Add/Edit Group forms (Issues #5–#6).
  - Standalone Add Exceptional Class form (Issue #8).
  - Room KMP SQLite schema & DAOs (will back `ScheduleRepository` seamlessly once multi-entity CRUD begins in Issues #4–#7).

## Capabilities

### New Capabilities
- `weekly-schedule`: Interactive Saturday–Friday RTL weekly and monthly calendar, live day selection updating the side (Desktop) or below-calendar (Mobile) class list, grade and status filter parity, Arabic class cards with grade color bars and all status/exceptional badges, empty states, and navigation to the Class State / Attendance view.

### Modified Capabilities
<!-- None — `app-shell` and `design-system` contracts remain intact; `SchedulePlaceholderScreen` is replaced by the real `ScheduleScreen`. -->

## Impact

- **Modified files**: `gradle/libs.versions.toml`, `composeApp/build.gradle.kts`, `navigation/Routes.kt`, `di/AppModule.kt`, `ui/shell/MoallemShell.kt`, `ui/screens/PlaceholderScreens.kt`, and `composeResources/values/strings.xml`.
- **New files**: `domain/model/ScheduleModels.kt`, `domain/schedule/ScheduleFilterEngine.kt`, `domain/schedule/CalendarCalculator.kt`, `data/repository/ScheduleRepository.kt`, `ui/schedule/ScheduleViewModel.kt`, `ui/schedule/ScheduleScreen.kt`, `ui/schedule/ClassSessionCard.kt`, `ui/schedule/ClassDetailStubScreen.kt`, and `commonTest/ScheduleViewModelTest.kt`.
- **Dependencies**: Adds `org.jetbrains.kotlinx:kotlinx-datetime:0.7.1` to `commonMain`.
