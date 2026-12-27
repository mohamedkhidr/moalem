# Tasks: Groups Directory & Group Details

Refs #5 (from `github_issues_for_ai_agents.md`)

## 1. Group Domain Models & Repository
- [x] 1.1 Create `StudyGroup` and `GroupFinancialSummary` in `composeApp/src/commonMain/kotlin/com/moalim/app/domain/model/GroupModels.kt`
- [x] 1.2 Create `GroupsRepository` and seeded `InMemoryGroupsRepository` in `composeApp/src/commonMain/kotlin/com/moalim/app/data/repository/GroupsRepository.kt`

## 2. ViewModels, DI & Unit Tests
- [x] 2.1 Implement `GroupsViewModel` and `GroupDetailsViewModel` (reusing `ScheduleFilterEngine`) in `composeApp/src/commonMain/kotlin/com/moalim/app/ui/groups/`
- [x] 2.2 Register `GroupsRepository`, `GroupsViewModel`, and parameterized `GroupDetailsViewModel` in `AppModule.kt`
- [x] 2.3 Write unit tests in `composeApp/src/commonTest/kotlin/com/moalim/app/GroupsViewModelTest.kt` verifying grade filtering and 1:1 Home Schedule class status filter parity in Group Details

## 3. Groups Directory & Group Details UI & Routing
- [x] 3.1 Build responsive RTL `GroupsScreen` and `GroupDetailsScreen` (reusing `ScheduleFilterBar` and `ClassSessionCard`) in `composeApp/src/commonMain/kotlin/com/moalim/app/ui/groups/`
- [x] 3.2 Add `GroupDetailsRoute(val groupId: String)` to `Routes.kt`, wire `GroupsScreen` & `GroupDetailsScreen` in `MoallemShell.kt`, and remove obsolete `GroupsPlaceholderScreen` from `PlaceholderScreens.kt`
- [x] 3.3 Run `openspec validate "issue-05-groups-directory-details" --strict` and verify all tasks and builds pass
