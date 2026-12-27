# Proposal: Statistics Dashboard & Settings

Refs #10 · Closes #10 (from `github_issues_for_ai_agents.md`)

## Why

The final two sections—`الإحصائيات` (Statistics) and `الإعدادات` (Settings)—still use placeholder screens. Teachers need a visual Statistics Dashboard (attendance rate trends, revenue breakdown by grade and group, and class completion vs. missed/cancelled metrics) alongside a full Settings screen featuring the teacher profile (`أ. كريم المنصور • رياضيات` or active registered teacher), persisted Dark/Light appearance toggle synced with `moallem_theme`, notification & QR attendance preferences, and Sign Out.

## What Changes

- **Statistics Dashboard (`StatisticsViewModel`, `StatisticsScreen`)**:
  - Computes real metrics dynamically from `ScheduleRepository`, `GroupsRepository`, and `StudentsRepository`.
  - Renders top-level KPI summary cards (overall attendance rate %, total collected revenue, class completion rate %, total active students).
  - Visual grade-by-grade **Attendance Rate Trends** bars and **Revenue Breakdown by Grade** bars using exact Moallem grade accent colors (`#2563EB`, `#16A34A`, `#EA580C`).
  - **Class Completion vs. Missed/Cancelled** breakdown card with crisp progress bars in both Dark and Light themes.
- **Settings Screen (`SettingsViewModel`, `SettingsScreen`)**:
  - Teacher Profile Card displaying active name, subject, and identifier (with fallback to `أ. كريم المنصور • رياضيات`).
  - **Appearance (`المظهر`)**: Dark Mode (default) / Light Mode toggle immediately updating the entire app and persisted via `moallem_theme`.
  - **Notifications & QR Attendance Preferences**: Class start reminders toggle, overdue payment alerts toggle, and instant QR check-in confirmation sound/haptics toggle.
  - **Sign Out (`تسجيل الخروج`)** button cleanly clearing the active session.
  - Removes `PlaceholderScreens.kt` entirely since all 10 issues are now implemented!

### Scope Across Targets
- **In Scope**: `commonMain` `StatisticsViewModel`, `StatisticsScreen`, `SettingsViewModel`, `SettingsScreen`, Koin DI, shell wiring, cleanup of `PlaceholderScreens.kt`, and `commonTest` unit tests.
- **Out of Scope**: Cloud analytics export and OS push-notification channel registration.

## Capabilities

### New Capabilities
- `statistics-dashboard`: Live teacher analytics showing attendance rate trends, revenue breakdown by grade/group, and class completion vs. missed/cancelled metrics across Dark and Light themes.
- `teacher-settings`: Teacher profile view, appearance Dark/Light toggle synced with `moallem_theme`, notification and QR attendance preference toggles, and session sign-out.

### Modified Capabilities
<!-- None -->

## Impact
- **Modified files**: `di/AppModule.kt`, `ui/shell/MoallemShell.kt`.
- **Removed files**: `ui/screens/PlaceholderScreens.kt` (all real screens now live).
- **New files**: `ui/statistics/StatisticsViewModel.kt`, `ui/statistics/StatisticsScreen.kt`, `ui/settings/SettingsViewModel.kt`, `ui/settings/SettingsScreen.kt`, and `commonTest/StatisticsAndSettingsTest.kt`.
