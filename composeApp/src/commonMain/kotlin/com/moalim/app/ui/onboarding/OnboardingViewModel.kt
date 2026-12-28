package com.moalim.app.ui.onboarding

import androidx.lifecycle.ViewModel
import com.moalim.app.data.repository.GroupsRepository
import com.moalim.app.data.repository.ScheduleRepository
import com.moalim.app.data.repository.SessionRepository
import com.moalim.app.domain.model.EducationStage
import com.moalim.app.domain.model.SecondaryGrade
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.datetime.DayOfWeek

data class OnboardingUiState(
    val currentStep: Int = 0,
    val totalSteps: Int = 4,
    val prefix: String = "أ.",
    val fullName: String = "",
    val city: String = "",
    val centerName: String = "",
    val subject: String = "الرياضيات",
    val selectedGrades: Set<SecondaryGrade> = SecondaryGrade.DEFAULT_SUPPORTED_GRADES,
    val firstGroupName: String = "",
    val firstGroupGrade: SecondaryGrade = SecondaryGrade.GRADE_ONE,
    val firstGroupFee: String = "",
    val isCompleted: Boolean = false,
) {
    val isFirstStep: Boolean
        get() = currentStep == 0

    val isLastStep: Boolean
        get() = currentStep == totalSteps - 1

    val displayTeacherName: String
        get() = "$prefix ${fullName.trim()}".trim()

    companion object {
        val PREFIX_OPTIONS = listOf("أ.", "م.", "د.")
        val SUBJECT_PRESETS = listOf(
            "الرياضيات",
            "الفيزياء",
            "الكيمياء",
            "اللغة العربية",
            "اللغة الإنجليزية",
            "الأحياء",
        )
    }
}

class OnboardingViewModel(
    private val sessionRepository: SessionRepository,
    private val groupsRepository: GroupsRepository? = null,
    private val scheduleRepository: ScheduleRepository? = null,
) : ViewModel() {
    private val _uiState = MutableStateFlow(
        run {
            val initialGrades = sessionRepository.sessionState.value.supportedGrades
                .ifEmpty { SecondaryGrade.DEFAULT_SUPPORTED_GRADES }
            OnboardingUiState(
                selectedGrades = initialGrades,
                firstGroupGrade = initialGrades.minBy { it.ordinal },
            )
        },
    )
    val uiState: StateFlow<OnboardingUiState> = _uiState.asStateFlow()

    fun onPrefixChange(prefix: String) {
        _uiState.update { it.copy(prefix = prefix) }
    }

    fun onFullNameChange(name: String) {
        _uiState.update { it.copy(fullName = name) }
    }

    fun onCityChange(city: String) {
        _uiState.update { it.copy(city = city) }
    }

    fun onCenterNameChange(center: String) {
        _uiState.update { it.copy(centerName = center) }
    }

    fun onSubjectChange(subject: String) {
        _uiState.update { it.copy(subject = subject) }
    }

    fun toggleGrade(grade: SecondaryGrade) {
        _uiState.update { state ->
            val updated = if (grade in state.selectedGrades && state.selectedGrades.size > 1) {
                state.selectedGrades - grade
            } else {
                state.selectedGrades + grade
            }
            val nextFirstGroupGrade = if (state.firstGroupGrade in updated) {
                state.firstGroupGrade
            } else {
                updated.minBy { it.ordinal }
            }
            state.copy(selectedGrades = updated, firstGroupGrade = nextFirstGroupGrade)
        }
    }

    fun toggleStage(stage: EducationStage) {
        _uiState.update { state ->
            val stageGrades = stage.grades.toSet()
            val allSelected = stageGrades.all { it in state.selectedGrades }
            val updated = if (allSelected) {
                val remaining = state.selectedGrades - stageGrades
                remaining.ifEmpty { setOf(stage.grades.first()) }
            } else {
                state.selectedGrades + stageGrades
            }
            val nextFirstGroupGrade = if (state.firstGroupGrade in updated) {
                state.firstGroupGrade
            } else {
                updated.minBy { it.ordinal }
            }
            state.copy(selectedGrades = updated, firstGroupGrade = nextFirstGroupGrade)
        }
    }

    fun onFirstGroupNameChange(name: String) {
        _uiState.update { it.copy(firstGroupName = name) }
    }

    fun onFirstGroupGradeChange(grade: SecondaryGrade) {
        _uiState.update { it.copy(firstGroupGrade = grade) }
    }

    fun onFirstGroupFeeChange(fee: String) {
        _uiState.update { it.copy(firstGroupFee = fee.filter { ch -> ch.isDigit() }) }
    }

    fun nextStep() {
        val current = _uiState.value
        if (current.isLastStep) {
            complete()
        } else {
            _uiState.update { it.copy(currentStep = it.currentStep + 1) }
        }
    }

    fun previousStep() {
        _uiState.update { state ->
            if (state.isFirstStep) state else state.copy(currentStep = state.currentStep - 1)
        }
    }

    fun goToStep(index: Int) {
        _uiState.update { state ->
            val clamped = index.coerceIn(0, state.totalSteps - 1)
            state.copy(currentStep = clamped)
        }
    }

    fun skip() {
        sessionRepository.completeOnboarding()
        _uiState.update { it.copy(isCompleted = true) }
    }

    fun complete() {
        val current = _uiState.value
        sessionRepository.updateSupportedGrades(current.selectedGrades)
        sessionRepository.updateTeacherProfile(
            fullName = current.displayTeacherName,
            subject = current.subject,
            identifier = SessionRepository.DEFAULT_TEACHER_PHONE,
            supportedGrades = current.selectedGrades,
        )
        val parsedFee = current.firstGroupFee.trim().toIntOrNull()
        if (groupsRepository != null && (current.firstGroupName.isNotBlank() || (parsedFee != null && parsedFee > 0))) {
            val savedGroup = groupsRepository.saveGroup(
                groupId = null,
                name = current.firstGroupName,
                grade = current.firstGroupGrade,
                daysOfWeek = setOf(DayOfWeek.SATURDAY, DayOfWeek.TUESDAY),
                startTimeLabel = "04:00 م",
                durationMinutes = 90,
                monthlyFeeEgp = parsedFee?.takeIf { it > 0 } ?: 400,
            )
            scheduleRepository?.syncGroupSchedule(savedGroup)
        }
        sessionRepository.completeOnboarding()
        _uiState.update { it.copy(isCompleted = true) }
    }
}
