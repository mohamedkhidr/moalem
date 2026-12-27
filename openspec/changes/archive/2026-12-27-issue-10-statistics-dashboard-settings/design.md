# Design: Statistics Dashboard & Settings

## Context
See `proposal.md` and `specs/statistics-dashboard/spec.md`, `specs/teacher-settings/spec.md`. Completes the final two screens of the Moallem application, retiring `PlaceholderScreens.kt`.

## Goals / Non-Goals
**Goals:** Live reactive statistics computed from `ScheduleRepository`, `GroupsRepository`, and `StudentsRepository`; rich Settings screen synced with `ThemeRepository` and `SessionRepository`.
**Non-Goals:** External charting libraries (pure Compose progress bars and custom KPI cards work identically across Android, iOS, and Desktop with exact theme token fidelity).

## Decisions
- `StatisticsViewModel(scheduleRepository, groupsRepository, studentsRepository)` computes `GradeMetric(grade, attendancePercent, collectedEgp, expectedEgp, studentCount)` and `ClassOutcomeBreakdown(completedCount, upcomingAndLiveCount, missedOrCancelledCount)`.
- `SettingsViewModel(themeRepository, sessionRepository)` exposes `SettingsUiState(teacherName, teacherSubject, teacherIdentifier, isDarkTheme, classRemindersEnabled, overdueAlertsEnabled, qrAudioFeedbackEnabled)` and delegates `toggleTheme()` directly to `themeRepository.toggleTheme()`.

## Risks / Trade-offs
- **[Risk] Zero-division when no classes are completed or no students exist** → Mitigation: Guard all percentage denominators cleanly (`if (total == 0) 0 else ...`).
