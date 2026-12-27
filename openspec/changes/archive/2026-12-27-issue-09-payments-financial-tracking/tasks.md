# Tasks: Payments & Financial Tracking

Refs #9 (from `github_issues_for_ai_agents.md`)

## 1. ViewModel, DI & Unit Tests
- [x] 1.1 Implement `PaymentsViewModel` (`PaymentsSummary`, `PaymentsUiState`, month/grade/group/status filters, one-tap `markAsPaid`) in `composeApp/src/commonMain/kotlin/com/moalim/app/ui/payments/PaymentsViewModel.kt` and register in `AppModule.kt`
- [x] 1.2 Write unit tests in `composeApp/src/commonTest/kotlin/com/moalim/app/PaymentsViewModelTest.kt` verifying KPI math, filtering, and immediate KPI + receipt updates on `markAsPaid`

## 2. Payments Screen & Shell Integration
- [x] 2.1 Build responsive RTL `PaymentsScreen` in `composeApp/src/commonMain/kotlin/com/moalim/app/ui/payments/PaymentsScreen.kt`
- [x] 2.2 Wire `PaymentsScreen` in `MoallemShell.kt` and remove obsolete `PaymentsPlaceholderScreen` from `PlaceholderScreens.kt`
- [x] 2.3 Verify `:composeApp:jvmTest` and `openspec validate "issue-09-payments-financial-tracking" --strict` pass
