# Design: Add / Edit Group Form

## Context
See `proposal.md` and `specs/group-management-form/spec.md`. Extends `GroupsRepository` and connects into `GroupsScreen` and `GroupDetailsScreen` from Issue #5.

## Goals / Non-Goals
**Goals:** Clean RTL form supporting both Create (`groupId == null`) and Edit (`groupId != null`), enforcing optional name, Friday inclusion, and zero Room/Max Capacity fields.
**Non-Goals:** Recurring class bulk-regeneration into `ScheduleRepository` (deferred until full calendar sync/DB layer).

## Decisions
- `GroupsRepository.saveGroup(...)`: creates a new `StudyGroup` with sequential ID (`grp-custom-N`) when `groupId == null`, or updates the matching group in place when `groupId != null`, updating `StateFlow<List<StudyGroup>>`.
- `GroupFormUiState(isEditMode, name, grade, selectedDays, startTimeLabel, durationMinutes, monthlyFeeInput, daysError, feeError, savedGroupId)` — explicitly contains NO `room` and NO `maxCapacity` properties!
- Validation: `selectedDays.isEmpty()` -> `"يرجى اختيار يوم واحد على الأقل"`; fee parsed via `AuthValidator.normalizeDigits` must be `> 0` -> `"يرجى إدخال اشتراك شهري صحيح"`.
- Navigation: `@Serializable data class GroupFormRoute(val groupId: String? = null)` registered in `MoallemShell.kt`.
- Koin: `viewModel { (groupId: String?) -> GroupFormViewModel(groupId, get()) }`.

## Risks / Trade-offs
- **[Risk] Arabic-Indic numerals entered in Monthly Fee field** → Mitigation: Normalize `٠-٩` to ASCII digits before parsing integer fee.
