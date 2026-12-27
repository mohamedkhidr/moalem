# Tasks: Add / Edit Group Form

Refs #6 (from `github_issues_for_ai_agents.md`)

## 1. Repository Mutation, ViewModel & Unit Tests
- [x] 1.1 Add `saveGroup(...)` to `GroupsRepository` and `InMemoryGroupsRepository`
- [x] 1.2 Implement `GroupFormViewModel` (optional name, Sat–Fri days including Friday, duration/time/fee validation, zero Room/Max Capacity fields) in `composeApp/src/commonMain/kotlin/com/moalim/app/ui/groups/GroupFormViewModel.kt` and register in `AppModule.kt`
- [x] 1.3 Write unit tests in `composeApp/src/commonTest/kotlin/com/moalim/app/GroupFormViewModelTest.kt` verifying blank-name creation, Friday selection, edit mode pre-population & update, and validation errors

## 2. Add / Edit Group UI & Navigation
- [x] 2.1 Build responsive RTL `GroupFormScreen` in `composeApp/src/commonMain/kotlin/com/moalim/app/ui/groups/GroupFormScreen.kt`
- [x] 2.2 Add `GroupFormRoute(val groupId: String? = null)` to `Routes.kt` and wire Create/Edit entry buttons in `MoallemShell.kt`
- [x] 2.3 Verify `:composeApp:jvmTest` and `openspec validate "issue-06-add-edit-group-form" --strict` pass
