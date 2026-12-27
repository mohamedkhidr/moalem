# Proposal: Groups Directory & Group Details (Matching Home Schedule Logic)

Refs #5 · Closes #5 (from `github_issues_for_ai_agents.md`)

## Why

The `المجموعات` tab currently displays a placeholder screen. Teachers need a Groups Directory to browse and filter their study groups by grade (with schedule summary, student count, and monthly fee) and a Group Details screen whose class scenarios and status filters match the Home Weekly Schedule 1:1 alongside Enrolled Students and Group Financial Summary tabs.

## What Changes

- **Study Group Domain & Repository**:
  - Add `StudyGroup` (`id`, optional `name`, `grade`, `daysOfWeek` including Friday, `startTimeLabel`, `durationMinutes`, `monthlyFeeEgp`) and `GroupFinancialSummary`.
  - Add `GroupsRepository` and `InMemoryGroupsRepository` seeded with the 6 groups (`grp-1a`, `grp-1b`, `grp-2a`, `grp-2b`, `grp-3a`, `grp-3b`) aligned with `ScheduleRepository`.
- **Groups Directory (`GroupsScreen`)**:
  - Grade filter chips matching the Home Schedule 1:1 (`الكل`, `الأول الثانوي`, `الثاني الثانوي`, `الثالث الثانوي`).
  - Responsive 2-column grid on Desktop (`>= 840.dp`) and single-column list on Mobile (`< 840.dp`) displaying grade accent bar, group name, schedule summary (Arabic days & time), enrolled student count, and monthly fee (`ج.م`).
- **Group Details (`GroupDetailsScreen`)**:
  - Three Arabic sections/tabs: **الحصص والجدول** (Classes), **الطلاب المسجلون** (Enrolled Students), and **الملخص المالي** (Financial Summary).
  - **1:1 Home Schedule Parity**: Reuses `ScheduleFilterEngine`, `ScheduleFilterBar(showGradeFilters = false)`, and `ClassSessionCard` directly so status filters (`الكل`, `قادمة`, `مكتملة`, `فائتة / ملغاة`) and interactive class state navigation (`ClassDetailRoute`) match the home Weekly Schedule identically.

### Scope Across Targets
- **In Scope**: `commonMain` models, `GroupsRepository`, `GroupsViewModel`, `GroupDetailsViewModel`, `GroupsScreen`, `GroupDetailsScreen`, `GroupDetailsRoute`, Koin DI wiring, and `commonTest` unit tests.
- **Out of Scope**: Add / Edit Group form (Issue #6), Add Student / Students Directory (Issue #7), and Payment recording mutations (Issue #9).

## Capabilities

### New Capabilities
- `groups-directory`: Study groups directory with Home-matching grade filter chips and Group Details featuring 1:1 Home Schedule class filtering/navigation, enrolled students list, and financial summary.

### Modified Capabilities
<!-- None -->

## Impact
- **Modified files**: `navigation/Routes.kt`, `di/AppModule.kt`, `ui/shell/MoallemShell.kt`, `ui/screens/PlaceholderScreens.kt`.
- **New files**: `domain/model/GroupModels.kt`, `data/repository/GroupsRepository.kt`, `ui/groups/GroupsViewModel.kt`, `ui/groups/GroupDetailsViewModel.kt`, `ui/groups/GroupsScreen.kt`, `ui/groups/GroupDetailsScreen.kt`, and `commonTest/GroupsViewModelTest.kt`.
