# Proposal: Add Exceptional Class Form (Exceptional Only)

Refs #8 · Closes #8 (from `github_issues_for_ai_agents.md`)

## Why

Teachers need a dedicated standalone form launched from the Weekly Schedule to add one-off review or extra sessions (**Exceptional Classes Only — `حصة استثنائية فقط`**), strictly preserving Moallem's domain invariant that regular/recurring classes come only from group schedules and makeup classes (`تعويضية`) come exclusively from Missed/Cancelled class screens.

## What Changes

- **Exceptional Class Creation Mutation (`ScheduleRepository.createExceptionalClass`)**:
  - Always creates a new `ClassSession` with `type = ClassSessionType.EXCEPTIONAL` and `status = ClassSessionStatus.UPCOMING`, seeds its attendance roster, and immediately emits the updated schedule so the Weekly Schedule displays it on the chosen date with an `استثنائية` badge.
- **Standalone Exceptional-Only Form (`AddExceptionalClassViewModel`, `AddExceptionalClassScreen`)**:
  - Fixed prominent badge indicating **حصة استثنائية فقط (`استثنائية`)** — zero `مجدولة` (scheduled) or `تعويضية` (makeup) type selectors exist anywhere in UI or state.
  - Fields: Grade (`الصف الدراسي`), dynamically filtered Group (`المجموعة`), Date picker pills (next 14 days in Arabic), start time & duration, and optional topic note.
- **Schedule Entry & Navigation**:
  - Add `AddExceptionalClassRoute` to `Routes.kt`, wire a primary `إضافة حصة استثنائية` button on `ScheduleScreen`, and route back to the Weekly Schedule after creation.

### Scope Across Targets
- **In Scope**: `commonMain` repository mutation, ViewModel, responsive RTL screen, navigation wiring, and `commonTest` unit tests.
- **Out of Scope**: Recurring class generator and makeup class creation (already handled exclusively inside Missed/Cancelled class detail screens in Issue #4).

## Capabilities

### New Capabilities
- `exceptional-class-form`: Standalone Add Class form strictly scoped to Exceptional classes (`حصة استثنائية فقط`) with grade-filtered group selection, date/time/duration, optional topic note, and immediate appearance in the Weekly Schedule with an `استثنائية` badge.

### Modified Capabilities
<!-- None -->

## Impact
- **Modified files**: `data/repository/ScheduleRepository.kt`, `ui/schedule/ScheduleScreen.kt`, `navigation/Routes.kt`, `di/AppModule.kt`, `ui/shell/MoallemShell.kt`.
- **New files**: `ui/schedule/AddExceptionalClassViewModel.kt`, `ui/schedule/AddExceptionalClassScreen.kt`, and `commonTest/AddExceptionalClassViewModelTest.kt`.
