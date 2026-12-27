# Proposal: Payments & Financial Tracking

Refs #9 · Closes #9 (from `github_issues_for_ai_agents.md`)

## Why

The `المالية` tab currently displays a placeholder screen. Teachers need real-time monthly financial visibility—summary KPI cards for Collected, Pending, and Overdue revenue, multi-dimensional filters (month, grade, group, payment status), and a one-tap **Mark as Paid (`تسجيل الدفع`)** action that records a receipt timestamp and immediately recalculates KPI totals.

## What Changes

- **Payments ViewModel (`PaymentsViewModel`)**:
  - Consumes `StudentsRepository`, `GroupsRepository`, and `DateProvider` reactively.
  - Computes monthly KPI summary cards (`collectedEgp`, `pendingEgp`, `overdueEgp`, `totalExpectedEgp`, `collectionRatePercent`).
  - Supports filtering by month (`ديسمبر 2026`, `نوفمبر 2026`, `أكتوبر 2026`), Grade, Group, and Payment Status (`الكل`, `مدفوع`, `متأخر`, `معلق`).
  - Exposes `markAsPaid(studentId)` generating a formatted Arabic receipt & date stamp (`إيصال #... • <date>`), updating the student row to `PAID` (`مدفوع`) and recalculating all KPI totals immediately.
- **Payments Screen (`PaymentsScreen`)**:
  - Responsive RTL KPI cards row, filter bar, student payment list with receipt metadata, and one-tap `تسجيل الدفع` action button on Pending/Overdue rows.
  - Replaces `PaymentsPlaceholderScreen` in `MoallemShell.kt`.

### Scope Across Targets
- **In Scope**: `commonMain` `PaymentsViewModel`, `PaymentsScreen`, Koin DI, shell wiring, and `commonTest` unit tests.
- **Out of Scope**: Payment gateway integrations and PDF receipt export.

## Capabilities

### New Capabilities
- `payments-tracking`: Monthly revenue KPI summary cards (collected, pending, overdue), month/grade/group/status filtering, and one-tap Mark as Paid with immediate receipt timestamp and KPI recalculation.

### Modified Capabilities
<!-- None -->

## Impact
- **Modified files**: `di/AppModule.kt`, `ui/shell/MoallemShell.kt`, `ui/screens/PlaceholderScreens.kt`.
- **New files**: `ui/payments/PaymentsViewModel.kt`, `ui/payments/PaymentsScreen.kt`, and `commonTest/PaymentsViewModelTest.kt`.
