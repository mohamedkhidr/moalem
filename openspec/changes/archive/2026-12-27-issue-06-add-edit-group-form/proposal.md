# Proposal: Add / Edit Group Form

Refs #6 · Closes #6 (from `github_issues_for_ai_agents.md`)

## Why

Issue #5 delivered the Groups Directory and Group Details views, but teachers cannot yet create new study groups or edit existing ones. Issue #6 adds a dedicated RTL Add / Edit Group form enforcing all Moallem product invariants: optional group name (with automatic grade + schedule fallback), all 7 days including Friday (`الجمعة`), class time & duration, monthly fee, and **strictly excluding** Room/Hall (`القاعة`) and Max Capacity (`السعة القصوى`) fields.

## What Changes

- **Group CRUD Mutations (`GroupsRepository`)**:
  - Add `saveGroup(groupId: String?, name: String?, grade: SecondaryGrade, daysOfWeek: Set<DayOfWeek>, startTimeLabel: String, durationMinutes: Int, monthlyFeeEgp: Int): StudyGroup`.
- **Add / Edit Group Form (`GroupFormViewModel`, `GroupFormScreen`)**:
  - **Optional Group Name (`اسم المجموعة (اختياري)`)**: Submitting an empty name succeeds cleanly and auto-labels using grade + selected days.
  - **Grade Selector (`الصف الدراسي`)**: `الأول الثانوي`, `الثاني الثانوي`, `الثالث الثانوي` (via `MoallemDropdown` or grade chips).
  - **Days of the Week (`أيام الحصص`)**: Interactive Saturday–Friday multi-select chips explicitly including **Friday (`الجمعة`)** (`السبت`, `الأحد`, `الإثنين`, `الثلاثاء`, `الأربعاء`, `الخميس`, `الجمعة`).
  - **Class Time (`توقيت الحصة`)**, **Duration (`مدة الحصة`)**, and **Monthly Fee (`الاشتراك الشهري`)** with clear Arabic validation errors (at least 1 day selected, valid positive fee, non-blank start time).
  - **No Room/Hall or Max Capacity fields** exist anywhere in the UI, state, or validation schema.
- **Navigation Wiring**:
  - Add `@Serializable data class GroupFormRoute(val groupId: String? = null)` to `Routes.kt` and connect the `إضافة مجموعة` button in `GroupsScreen` and `تعديل المجموعة` button in `GroupDetailsScreen`.

### Scope Across Targets
- **In Scope**: `commonMain` repository mutation, `GroupFormViewModel`, `GroupFormScreen`, `GroupFormRoute`, Koin DI, and `commonTest` unit tests verifying optional name, Friday selection, edit persistence, and validation rules.
- **Out of Scope**: Group deletion / archiving and Room KMP SQLite persistence.

## Capabilities

### New Capabilities
- `group-management-form`: Add and Edit Study Group form with optional group name, Saturday-through-Friday day selection (including Friday), time/duration/monthly fee validation, and explicit exclusion of Room/Hall and Max Capacity inputs.

### Modified Capabilities
<!-- None -->

## Impact
- **Modified files**: `data/repository/GroupsRepository.kt`, `navigation/Routes.kt`, `di/AppModule.kt`, `ui/shell/MoallemShell.kt`.
- **New files**: `ui/groups/GroupFormViewModel.kt`, `ui/groups/GroupFormScreen.kt`, and `commonTest/GroupFormViewModelTest.kt`.
