package com.moalim.app

import com.moalim.app.data.repository.InMemoryGroupsRepository
import com.moalim.app.data.repository.InMemoryStudentsRepository
import com.moalim.app.domain.model.PaymentStatus
import com.moalim.app.domain.model.SecondaryGrade
import com.moalim.app.domain.schedule.DateProvider
import com.moalim.app.ui.payments.PaymentsViewModel
import kotlinx.datetime.LocalDate
import kotlinx.datetime.Month
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class PaymentsViewModelTest {

    private class FixedDateProvider(private val date: LocalDate) : DateProvider {
        override fun today(): LocalDate = date
    }

    @Test
    fun markingOverdueStudentAsPaidImmediatelyUpdatesKpisAndReceipt() {
        val studentsRepo = InMemoryStudentsRepository()
        val groupsRepo = InMemoryGroupsRepository()
        val vm = PaymentsViewModel(
            studentsRepository = studentsRepo,
            groupsRepository = groupsRepo,
            dateProvider = FixedDateProvider(LocalDate(2026, Month.DECEMBER, 27)),
        )

        val initialCollected = vm.uiState.value.summary.collectedEgp
        val initialOverdue = vm.uiState.value.summary.overdueEgp
        assertTrue(initialOverdue > 0)

        // stu-108 is Grade 3 OVERDUE owing 500 EGP
        assertTrue(vm.markAsPaid("stu-108"))

        assertEquals(initialCollected + 500, vm.uiState.value.summary.collectedEgp)
        assertEquals(initialOverdue - 500, vm.uiState.value.summary.overdueEgp)

        val updatedStudent = studentsRepo.students.value.first { it.id == "stu-108" }
        assertEquals(PaymentStatus.PAID, updatedStudent.paymentStatus)
        assertNotNull(updatedStudent.lastReceiptLabel)

        // Filtering narrows accurately
        vm.selectGrade(SecondaryGrade.GRADE_THREE)
        vm.selectPaymentStatus(PaymentStatus.PAID)
        assertTrue(vm.uiState.value.filteredRecords.all { it.grade == SecondaryGrade.GRADE_THREE && it.paymentStatus == PaymentStatus.PAID })
    }
}
