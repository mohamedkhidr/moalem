# Design: Add Exceptional Class Form

## Context
See `proposal.md` and `specs/exceptional-class-form/spec.md`. Builds directly on `ScheduleRepository` and `GroupsRepository`.

## Goals / Non-Goals
**Goals:** Strictly exceptional-only form (`ClassSessionType.EXCEPTIONAL` hardcoded in repository mutation), dynamic grade-to-group dropdown, Arabic date pills + time/duration selectors, and immediate visibility on the Weekly Schedule.
**Non-Goals:** Creating regular or makeup sessions from this form.

## Decisions
- `ScheduleRepository.createExceptionalClass(group: StudyGroup, date: LocalDate, startTimeLabel: String, endTimeLabel: String, topicNote: String?): ClassSession` always creates `type = ClassSessionType.EXCEPTIONAL`, `status = ClassSessionStatus.UPCOMING`.
- `AddExceptionalClassViewModel` has NO `classType` mutable field — the type is fixed as `ClassSessionType.EXCEPTIONAL`.
- `AddExceptionalClassRoute` wired into `MoallemShell.kt` and triggered from a button in `ScheduleScreen`.

## Risks / Trade-offs
- **[Risk] Computing end time label cleanly from start time + duration** → Mitigation: Provide explicit Arabic start-to-end time presets paired with duration selection (`60`/`90`/`120` min) so time ranges always format cleanly.
