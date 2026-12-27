package com.moalim.app.ui.payments

import androidx.lifecycle.ViewModel
import com.moalim.app.data.repository.GroupsRepository
import com.moalim.app.data.repository.StudentsRepository
import com.moalim.app.domain.model.PaymentStatus
import com.moalim.app.domain.model.SecondaryGrade
import com.moalim.app.domain.model.StudentRecord
import com.moalim.app.domain.model.StudyGroup
import com.moalim.app.domain.schedule.CalendarCalculator
import com.moalim.app.domain.schedule.DateProvider
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class PaymentsSummary(
    val collectedEgp: Int = 0,
    val pendingEgp: Int = 0,
    val overdueEgp: Int = 0,
    val paidCount: Int = 0,
    val pendingCount: Int = 0,
    val overdueCount: Int = 0,
) {
    val totalExpectedEgp: Int
        get() = collectedEgp + pendingEgp + overdueEgp

    val collectionPercent: Int
        get() = if (totalExpectedEgp == 0) 0 else (collectedEgp * 100) / totalExpectedEgp
}

data class PaymentsUiState(
    val availableMonths: List<String> = listOf("ديسمبر 2026", "نوفمبر 2026", "أكتوبر 2026"),
    val selectedMonth: String = "ديسمبر 2026",
    val selectedGrade: SecondaryGrade? = null,
    val selectedGroupId: String? = null,
    val selectedPaymentStatus: PaymentStatus? = null,
    val availableGroups: List<StudyGroup> = emptyList(),
    val groupNamesById: Map<String, String> = emptyMap(),
    val filteredRecords: List<StudentRecord> = emptyList(),
    val summary: PaymentsSummary = PaymentsSummary(),
    val lastActionFeedback: String? = null,
)

class PaymentsViewModel(
    private val studentsRepository: StudentsRepository,
    private val groupsRepository: GroupsRepository,
    private val dateProvider: DateProvider,
) : ViewModel() {
    val studentsSource: StateFlow<List<StudentRecord>> = studentsRepository.students
    val groupsSource: StateFlow<List<StudyGroup>> = groupsRepository.groups

    private var receiptSequence: Int = 500

    private val _uiState = MutableStateFlow(buildState())
    val uiState: StateFlow<PaymentsUiState> = _uiState.asStateFlow()

    fun refresh() {
        val c = _uiState.value
        _uiState.value = buildState(
            selectedMonth = c.selectedMonth,
            selectedGrade = c.selectedGrade,
            selectedGroupId = c.selectedGroupId,
            selectedPaymentStatus = c.selectedPaymentStatus,
            feedback = c.lastActionFeedback,
        )
    }

    fun selectMonth(month: String) {
        val c = _uiState.value
        _uiState.value = buildState(
            selectedMonth = month,
            selectedGrade = c.selectedGrade,
            selectedGroupId = c.selectedGroupId,
            selectedPaymentStatus = c.selectedPaymentStatus,
        )
    }

    fun selectGrade(grade: SecondaryGrade?) {
        val c = _uiState.value
        _uiState.value = buildState(
            selectedMonth = c.selectedMonth,
            selectedGrade = grade,
            selectedGroupId = null,
            selectedPaymentStatus = c.selectedPaymentStatus,
        )
    }

    fun selectGroup(groupId: String?) {
        val c = _uiState.value
        _uiState.value = buildState(
            selectedMonth = c.selectedMonth,
            selectedGrade = c.selectedGrade,
            selectedGroupId = groupId,
            selectedPaymentStatus = c.selectedPaymentStatus,
        )
    }

    fun selectPaymentStatus(status: PaymentStatus?) {
        val c = _uiState.value
        _uiState.value = buildState(
            selectedMonth = c.selectedMonth,
            selectedGrade = c.selectedGrade,
            selectedGroupId = c.selectedGroupId,
            selectedPaymentStatus = status,
        )
    }

    fun markAsPaid(studentId: String): Boolean {
        val receipt = "إيصال #${receiptSequence++} • ${CalendarCalculator.formatFullArabicDate(dateProvider.today())}"
        val success = studentsRepository.markStudentPaid(studentId, receipt)
        if (success) {
            val c = _uiState.value
            _uiState.value = buildState(
                selectedMonth = c.selectedMonth,
                selectedGrade = c.selectedGrade,
                selectedGroupId = c.selectedGroupId,
                selectedPaymentStatus = c.selectedPaymentStatus,
                feedback = "تم تسجيل الدفع وإصدار $receipt",
            )
        }
        return success
    }

    private fun buildState(
        selectedMonth: String = "ديسمبر 2026",
        selectedGrade: SecondaryGrade? = null,
        selectedGroupId: String? = null,
        selectedPaymentStatus: PaymentStatus? = null,
        feedback: String? = null,
    ): PaymentsUiState {
        val allGroups = groupsRepository.groups.value
        val availableGroups = if (selectedGrade == null) allGroups else allGroups.filter { it.grade == selectedGrade }
        val scopedRecords = studentsRepository.students.value.filter { student ->
            val matchesMonth = student.paymentMonthLabel == selectedMonth
            val matchesGrade = selectedGrade == null || student.grade == selectedGrade
            val matchesGroup = selectedGroupId == null || student.groupId == selectedGroupId
            matchesMonth && matchesGrade && matchesGroup
        }

        val summary = PaymentsSummary(
            collectedEgp = scopedRecords.filter { it.paymentStatus == PaymentStatus.PAID }.sumOf { it.monthlyFeeEgp },
            pendingEgp = scopedRecords.filter { it.paymentStatus == PaymentStatus.PENDING }.sumOf { it.monthlyFeeEgp },
            overdueEgp = scopedRecords.filter { it.paymentStatus == PaymentStatus.OVERDUE }.sumOf { it.monthlyFeeEgp },
            paidCount = scopedRecords.count { it.paymentStatus == PaymentStatus.PAID },
            pendingCount = scopedRecords.count { it.paymentStatus == PaymentStatus.PENDING },
            overdueCount = scopedRecords.count { it.paymentStatus == PaymentStatus.OVERDUE },
        )

        val visible = if (selectedPaymentStatus == null) {
            scopedRecords
        } else {
            scopedRecords.filter { it.paymentStatus == selectedPaymentStatus }
        }

        return PaymentsUiState(
            selectedMonth = selectedMonth,
            selectedGrade = selectedGrade,
            selectedGroupId = selectedGroupId,
            selectedPaymentStatus = selectedPaymentStatus,
            availableGroups = availableGroups,
            groupNamesById = allGroups.associate { it.id to it.displayName },
            filteredRecords = visible,
            summary = summary,
            lastActionFeedback = feedback,
        )
    }
}
