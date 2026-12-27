# Design: Payments & Financial Tracking

## Context
See `proposal.md` and `specs/payments-tracking/spec.md`. Reuses `StudentsRepository` (`students`, `markStudentPaid`) and `GroupsRepository` from Issues #5–#7.

## Goals / Non-Goals
**Goals:** Live KPI math synced with `StudentsRepository`, month/grade/group/status filtering, and instant one-tap `markAsPaid`.
**Non-Goals:** Partial installments or external billing gateways.

## Decisions
- `PaymentsSummary(collectedEgp, pendingEgp, overdueEgp, paidCount, pendingCount, overdueCount)` computed across students matching the selected month/grade/group so KPI cards stay completely consistent with the active scope.
- `PaymentsViewModel.markAsPaid(studentId)` formats receipt stamp using `CalendarCalculator.formatFullArabicDate(dateProvider.today())`, invokes `studentsRepository.markStudentPaid(...)`, and synchronously rebuilds `PaymentsUiState`.

## Risks / Trade-offs
- **[Risk] Showing empty list when viewing historical months** → Mitigation: Seed default month to `"ديسمبر 2026"` matching `StudentRecord.paymentMonthLabel` and display a clean Arabic empty state for months without records.
