package com.moalim.app.ui.students

import androidx.lifecycle.ViewModel
import com.moalim.app.data.repository.GroupsRepository
import com.moalim.app.data.repository.StudentsRepository
import com.moalim.app.domain.model.PaymentStatus
import com.moalim.app.domain.model.SecondaryGrade
import com.moalim.app.domain.model.StudentRecord
import com.moalim.app.domain.model.StudyGroup
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class StudentsUiState(
    val searchQuery: String = "",
    val selectedGrade: SecondaryGrade? = null,
    val selectedGroupId: String? = null,
    val selectedPaymentStatus: PaymentStatus? = null,
    val availableGroups: List<StudyGroup> = emptyList(),
    val students: List<StudentRecord> = emptyList(),
    val groupNamesById: Map<String, String> = emptyMap(),
    val qrDialogStudent: StudentRecord? = null,
)

class StudentsViewModel(
    private val studentsRepository: StudentsRepository,
    private val groupsRepository: GroupsRepository,
) : ViewModel() {
    val studentsSource: StateFlow<List<StudentRecord>> = studentsRepository.students
    val groupsSource: StateFlow<List<StudyGroup>> = groupsRepository.groups

    private val _uiState = MutableStateFlow(buildState())
    val uiState: StateFlow<StudentsUiState> = _uiState.asStateFlow()

    fun refresh() {
        val c = _uiState.value
        _uiState.value = buildState(
            searchQuery = c.searchQuery,
            selectedGrade = c.selectedGrade,
            selectedGroupId = c.selectedGroupId,
            selectedPaymentStatus = c.selectedPaymentStatus,
            qrDialogStudent = c.qrDialogStudent,
        )
    }

    fun onSearchQueryChange(query: String) {
        val c = _uiState.value
        _uiState.value = buildState(
            searchQuery = query,
            selectedGrade = c.selectedGrade,
            selectedGroupId = c.selectedGroupId,
            selectedPaymentStatus = c.selectedPaymentStatus,
            qrDialogStudent = c.qrDialogStudent,
        )
    }

    fun selectGrade(grade: SecondaryGrade?) {
        val c = _uiState.value
        _uiState.value = buildState(
            searchQuery = c.searchQuery,
            selectedGrade = grade,
            selectedGroupId = null,
            selectedPaymentStatus = c.selectedPaymentStatus,
            qrDialogStudent = c.qrDialogStudent,
        )
    }

    fun selectGroup(groupId: String?) {
        val c = _uiState.value
        _uiState.value = buildState(
            searchQuery = c.searchQuery,
            selectedGrade = c.selectedGrade,
            selectedGroupId = groupId,
            selectedPaymentStatus = c.selectedPaymentStatus,
            qrDialogStudent = c.qrDialogStudent,
        )
    }

    fun selectPaymentStatus(status: PaymentStatus?) {
        val c = _uiState.value
        _uiState.value = buildState(
            searchQuery = c.searchQuery,
            selectedGrade = c.selectedGrade,
            selectedGroupId = c.selectedGroupId,
            selectedPaymentStatus = status,
            qrDialogStudent = c.qrDialogStudent,
        )
    }

    fun openQrDialog(student: StudentRecord) {
        _uiState.update { it.copy(qrDialogStudent = student) }
    }

    fun dismissQrDialog() {
        _uiState.update { it.copy(qrDialogStudent = null) }
    }

    private fun buildState(
        searchQuery: String = "",
        selectedGrade: SecondaryGrade? = null,
        selectedGroupId: String? = null,
        selectedPaymentStatus: PaymentStatus? = null,
        qrDialogStudent: StudentRecord? = null,
    ): StudentsUiState {
        val allGroups = groupsRepository.groups.value
        val availableGroups = if (selectedGrade == null) {
            allGroups
        } else {
            allGroups.filter { it.grade == selectedGrade }
        }
        val query = searchQuery.trim()
        val filtered = studentsRepository.students.value.filter { student ->
            val matchesGrade = selectedGrade == null || student.grade == selectedGrade
            val matchesGroup = selectedGroupId == null || student.groupId == selectedGroupId
            val matchesPayment = selectedPaymentStatus == null || student.paymentStatus == selectedPaymentStatus
            val matchesQuery = query.isEmpty() ||
                student.fullName.contains(query, ignoreCase = true) ||
                student.phone.contains(query) ||
                student.qrCode.contains(query, ignoreCase = true)
            matchesGrade && matchesGroup && matchesPayment && matchesQuery
        }
        return StudentsUiState(
            searchQuery = searchQuery,
            selectedGrade = selectedGrade,
            selectedGroupId = selectedGroupId,
            selectedPaymentStatus = selectedPaymentStatus,
            availableGroups = availableGroups,
            students = filtered,
            groupNamesById = allGroups.associate { it.id to it.displayName },
            qrDialogStudent = qrDialogStudent,
        )
    }
}
