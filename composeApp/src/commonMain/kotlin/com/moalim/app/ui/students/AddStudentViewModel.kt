package com.moalim.app.ui.students

import androidx.lifecycle.ViewModel
import com.moalim.app.data.repository.GroupsRepository
import com.moalim.app.data.repository.ScheduleRepository
import com.moalim.app.data.repository.SessionRepository
import com.moalim.app.data.repository.StudentsRepository
import com.moalim.app.domain.model.SecondaryGrade
import com.moalim.app.domain.model.StudentRecord
import com.moalim.app.domain.model.StudyGroup
import com.moalim.app.domain.validation.AuthValidator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class AddStudentUiState(
    val fullName: String = "",
    val phone: String = "",
    val parentPhone: String = "",
    val availableGrades: List<SecondaryGrade> = SecondaryGrade.DEFAULT_SUPPORTED_GRADES.sortedBy { it.ordinal },
    val selectedGrade: SecondaryGrade = SecondaryGrade.GRADE_ONE,
    val availableGroups: List<StudyGroup> = emptyList(),
    val selectedGroup: StudyGroup? = null,
    val previewQrCode: String = "",
    val fullNameError: String? = null,
    val phoneError: String? = null,
    val parentPhoneError: String? = null,
    val groupError: String? = null,
    val savedStudent: StudentRecord? = null,
) {
    val autoCalculatedFeeEgp: Int
        get() = selectedGroup?.monthlyFeeEgp ?: 0
}

class AddStudentViewModel(
    private val studentsRepository: StudentsRepository,
    private val groupsRepository: GroupsRepository,
    private val scheduleRepository: ScheduleRepository? = null,
    private val sessionRepository: SessionRepository? = null,
) : ViewModel() {
    private val _uiState = MutableStateFlow(buildInitialState())
    val uiState: StateFlow<AddStudentUiState> = _uiState.asStateFlow()

    fun onFullNameChange(value: String) {
        _uiState.update { it.copy(fullName = value, fullNameError = null) }
    }

    fun onPhoneChange(value: String) {
        _uiState.update { it.copy(phone = value, phoneError = null) }
    }

    fun onParentPhoneChange(value: String) {
        _uiState.update { it.copy(parentPhone = value, parentPhoneError = null) }
    }

    fun onGradeChange(grade: SecondaryGrade) {
        val matchingGroups = groupsRepository.groupsByGrade(grade)
        _uiState.update {
            it.copy(
                selectedGrade = grade,
                availableGroups = matchingGroups,
                selectedGroup = matchingGroups.firstOrNull(),
                groupError = null,
            )
        }
    }

    fun onGroupSelected(group: StudyGroup) {
        _uiState.update { it.copy(selectedGroup = group, groupError = null) }
    }

    fun submit(): Boolean {
        val current = _uiState.value
        val fullNameError = AuthValidator.validateFullName(current.fullName)
        val phoneError = validatePhone(current.phone, "يرجى إدخال رقم هاتف الطالب بشكل صحيح")
        val parentPhoneError = validatePhone(current.parentPhone, "يرجى إدخال رقم ولي الأمر بشكل صحيح")
        val groupError = if (current.selectedGroup == null) {
            "يرجى اختيار مجموعة متاحة لهذا الصف"
        } else {
            null
        }

        if (listOf(fullNameError, phoneError, parentPhoneError, groupError).any { it != null }) {
            _uiState.update {
                it.copy(
                    fullNameError = fullNameError,
                    phoneError = phoneError,
                    parentPhoneError = parentPhoneError,
                    groupError = groupError,
                )
            }
            return false
        }

        val group = current.selectedGroup!!
        val saved = studentsRepository.addStudent(
            fullName = current.fullName,
            phone = current.phone,
            parentPhone = current.parentPhone,
            grade = current.selectedGrade,
            groupId = group.id,
            monthlyFeeEgp = group.monthlyFeeEgp,
        )
        scheduleRepository?.syncStudentToGroupSessions(saved)
        _uiState.update { it.copy(savedStudent = saved) }
        return true
    }

    private fun validatePhone(raw: String, message: String): String? {
        val normalized = AuthValidator.normalizeDigits(raw.trim()).replace(Regex("[\\s\\-+()]+"), "")
        return if (Regex("^\\d{10,15}$").matches(normalized)) null else message
    }

    private fun buildInitialState(): AddStudentUiState {
        val supported = sessionRepository?.sessionState?.value?.orderedSupportedGrades
            ?.takeIf { it.isNotEmpty() }
            ?: SecondaryGrade.DEFAULT_SUPPORTED_GRADES.sortedBy { it.ordinal }
        val groupGrades = groupsRepository.groups.value.map { it.grade }
        val availableGrades = (supported + groupGrades).distinct().sortedBy { it.ordinal }
        val initialGrade = availableGrades.firstOrNull { groupsRepository.groupsByGrade(it).isNotEmpty() }
            ?: availableGrades.first()
        val matching = groupsRepository.groupsByGrade(initialGrade)
        return AddStudentUiState(
            availableGrades = availableGrades,
            selectedGrade = initialGrade,
            availableGroups = matching,
            selectedGroup = matching.firstOrNull(),
            previewQrCode = studentsRepository.nextPreviewQrCode(),
        )
    }
}
