package com.moalim.app.ui.groups

import androidx.lifecycle.ViewModel
import com.moalim.app.data.repository.GroupsRepository
import com.moalim.app.data.repository.ScheduleRepository
import com.moalim.app.data.repository.SessionRepository
import com.moalim.app.domain.model.SecondaryGrade
import com.moalim.app.domain.validation.AuthValidator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.datetime.DayOfWeek

data class GroupFormUiState(
    val groupId: String? = null,
    val name: String = "",
    val availableGrades: List<SecondaryGrade> = SecondaryGrade.DEFAULT_SUPPORTED_GRADES.sortedBy { it.ordinal },
    val grade: SecondaryGrade = SecondaryGrade.GRADE_ONE,
    val selectedDays: Set<DayOfWeek> = setOf(DayOfWeek.SATURDAY, DayOfWeek.TUESDAY),
    val startTimeLabel: String = "04:00 م",
    val durationMinutes: Int = 90,
    val monthlyFeeInput: String = "400",
    val daysError: String? = null,
    val feeError: String? = null,
    val savedGroupId: String? = null,
) {
    val isEditMode: Boolean
        get() = groupId != null
}

class GroupFormViewModel(
    private val groupId: String?,
    private val groupsRepository: GroupsRepository,
    private val scheduleRepository: ScheduleRepository? = null,
    private val sessionRepository: SessionRepository? = null,
) : ViewModel() {
    private val _uiState = MutableStateFlow(buildInitialState())
    val uiState: StateFlow<GroupFormUiState> = _uiState.asStateFlow()

    fun onNameChange(value: String) {
        _uiState.update { it.copy(name = value) }
    }

    fun onGradeChange(grade: SecondaryGrade) {
        _uiState.update { it.copy(grade = grade) }
    }

    fun toggleDay(day: DayOfWeek) {
        _uiState.update { state ->
            val updated = if (day in state.selectedDays) {
                state.selectedDays - day
            } else {
                state.selectedDays + day
            }
            state.copy(selectedDays = updated, daysError = null)
        }
    }

    fun onStartTimeChange(timeLabel: String) {
        _uiState.update { it.copy(startTimeLabel = timeLabel) }
    }

    fun onDurationChange(durationMinutes: Int) {
        _uiState.update { it.copy(durationMinutes = durationMinutes) }
    }

    fun onMonthlyFeeChange(value: String) {
        _uiState.update { it.copy(monthlyFeeInput = value, feeError = null) }
    }

    fun submit(): Boolean {
        val current = _uiState.value
        val daysError = if (current.selectedDays.isEmpty()) {
            "يرجى اختيار يوم واحد على الأقل للحصص"
        } else {
            null
        }
        val parsedFee = AuthValidator.normalizeDigits(current.monthlyFeeInput.trim()).toIntOrNull()
        val feeError = if (parsedFee == null || parsedFee <= 0) {
            "يرجى إدخال قيمة اشتراك شهري صحيحة"
        } else {
            null
        }

        if (daysError != null || feeError != null) {
            _uiState.update { it.copy(daysError = daysError, feeError = feeError) }
            return false
        }

        val saved = groupsRepository.saveGroup(
            groupId = groupId,
            name = current.name,
            grade = current.grade,
            daysOfWeek = current.selectedDays,
            startTimeLabel = current.startTimeLabel,
            durationMinutes = current.durationMinutes,
            monthlyFeeEgp = parsedFee!!,
        )
        scheduleRepository?.syncGroupSchedule(saved)
        _uiState.update { it.copy(savedGroupId = saved.id) }
        return true
    }

    private fun buildInitialState(): GroupFormUiState {
        val existing = groupId?.let { groupsRepository.getGroupById(it) }
        val supported = sessionRepository?.sessionState?.value?.orderedSupportedGrades
            ?.takeIf { it.isNotEmpty() }
            ?: SecondaryGrade.DEFAULT_SUPPORTED_GRADES.sortedBy { it.ordinal }
        val availableGrades = if (existing != null && existing.grade !in supported) {
            (supported + existing.grade).sortedBy { it.ordinal }
        } else {
            supported
        }
        return if (existing != null) {
            GroupFormUiState(
                groupId = existing.id,
                name = existing.name.orEmpty(),
                availableGrades = availableGrades,
                grade = existing.grade,
                selectedDays = existing.daysOfWeek,
                startTimeLabel = existing.startTimeLabel,
                durationMinutes = existing.durationMinutes,
                monthlyFeeInput = existing.monthlyFeeEgp.toString(),
            )
        } else {
            GroupFormUiState(
                availableGrades = availableGrades,
                grade = availableGrades.first(),
            )
        }
    }
}
