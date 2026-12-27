# Tasks: Students Directory & Add Student

Refs #7 (from `github_issues_for_ai_agents.md`)

## 1. Student Models, Repository & Unit Tests
- [x] 1.1 Create `PaymentStatus` and `StudentRecord` in `composeApp/src/commonMain/kotlin/com/moalim/app/domain/model/StudentModels.kt`
- [x] 1.2 Create `StudentsRepository` and seeded `InMemoryStudentsRepository` in `composeApp/src/commonMain/kotlin/com/moalim/app/data/repository/StudentsRepository.kt`
- [x] 1.3 Implement `StudentsViewModel` and `AddStudentViewModel` (with dynamic `groupsByGrade` filtering and live QR preview metadata) in `composeApp/src/commonMain/kotlin/com/moalim/app/ui/students/` and register in `AppModule.kt`
- [x] 1.4 Write unit tests in `composeApp/src/commonTest/kotlin/com/moalim/app/StudentsViewModelTest.kt` verifying search/grade/group/payment filtering, dynamic grade-to-group switching, live fee calculation, validation, and saving a new student

## 2. Students Directory, Add Student & Live QR UI
- [x] 2.1 Build reusable `StudentQrCard` composable with deterministic QR visual matrix in `composeApp/src/commonMain/kotlin/com/moalim/app/ui/students/StudentQrCard.kt`
- [x] 2.2 Build responsive RTL `StudentsScreen` (search, grade/group/payment filters, QR modal) and `AddStudentScreen` (dynamic group selector + live QR card preview side-by-side on Desktop / stacked on Mobile)
- [x] 2.3 Add `AddStudentRoute` to `Routes.kt`, wire `StudentsScreen` & `AddStudentScreen` in `MoallemShell.kt`, and remove obsolete `StudentsPlaceholderScreen` from `PlaceholderScreens.kt`
- [x] 2.4 Verify `:composeApp:jvmTest` and `openspec validate "issue-07-students-directory-add-qr" --strict` pass
