# Design: Groups Directory & Group Details

## Context
See `proposal.md` and `specs/groups-directory/spec.md`. Reuses `SecondaryGrade`, `ClassStatusFilter`, `ScheduleFilterEngine`, `ScheduleFilterBar`, and `ClassSessionCard` from Issue #3 for 100% parity between Home Schedule and Group Details.

## Goals / Non-Goals
**Goals:** Shared `GroupsRepository` backed by `StateFlow<List<StudyGroup>>`, `GroupsViewModel`, parameterized `GroupDetailsViewModel(groupId)`, and responsive Desktop/Mobile UI.
**Non-Goals:** Add/Edit Group creation mutations (Issue #6 extends `GroupsRepository`).

## Decisions
- `StudyGroup(id, name: String?, grade, daysOfWeek: Set<DayOfWeek>, startTimeLabel, durationMinutes, monthlyFeeEgp, enrolledStudentCount)` with `displayTitle` auto-generating `"${grade.arabicLabel} — ${scheduleSummary()}"` when `name` is blank (preparing cleanly for Issue #6 optional group name!).
- `GroupDetailsViewModel(groupId, groupsRepository, scheduleRepository)` computes `filteredSessions = ScheduleFilterEngine.filterSessions(groupSessions, gradeFilter = null, statusFilter = selectedStatus)` so status filter semantics (`قادمة` -> `UPCOMING`+`LIVE`, `فائتة / ملغاة` -> `MISSED`+`CANCELLED`) are guaranteed 1:1 with Home Schedule.
- Navigation: `@Serializable data class GroupDetailsRoute(val groupId: String)` added to `Routes.kt` and wired in `MoallemShell.kt`.
- Koin: `singleOf(::InMemoryGroupsRepository) bind GroupsRepository::class`, `viewModelOf(::GroupsViewModel)`, `viewModel { (groupId: String) -> GroupDetailsViewModel(groupId, get(), get()) }`.

## Risks / Trade-offs
- **[Risk] Drift between group student count and attendance roster** → Mitigation: Derive enrolled students preview from `ScheduleRepository` / shared student repository once Issue #7 arrives while keeping consistent seeded counts today.
