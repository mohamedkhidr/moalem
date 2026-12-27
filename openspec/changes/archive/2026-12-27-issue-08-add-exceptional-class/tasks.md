# Tasks: Add Exceptional Class Form

Refs #8 (from `github_issues_for_ai_agents.md`)

## 1. Repository Mutation, ViewModel & Unit Tests
- [x] 1.1 Add `createExceptionalClass(...)` to `ScheduleRepository` and `InMemoryScheduleRepository`
- [x] 1.2 Implement `AddExceptionalClassViewModel` (fixed `ClassSessionType.EXCEPTIONAL`, dynamic `groupsByGrade`) and register in `AppModule.kt`
- [x] 1.3 Write unit tests in `composeApp/src/commonTest/kotlin/com/moalim/app/AddExceptionalClassViewModelTest.kt` verifying grade-filtered group selection and that created sessions are always `EXCEPTIONAL` + `UPCOMING` on the chosen date

## 2. Exceptional-Only UI & Navigation
- [x] 2.1 Build responsive RTL `AddExceptionalClassScreen` with fixed `استثنائية` badge (no `مجدولة` or `تعويضية` selectors)
- [x] 2.2 Add `AddExceptionalClassRoute` to `Routes.kt`, add `إضافة حصة استثنائية` trigger on `ScheduleScreen`, and wire in `MoallemShell.kt`
- [x] 2.3 Verify `:composeApp:jvmTest` and `openspec validate "issue-08-add-exceptional-class" --strict` pass
