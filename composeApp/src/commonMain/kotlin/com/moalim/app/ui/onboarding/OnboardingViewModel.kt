package com.moalim.app.ui.onboarding

import androidx.lifecycle.ViewModel
import com.moalim.app.data.repository.SessionRepository
import com.moalim.app.domain.model.SecondaryGrade
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class OnboardingUiState(
    val currentStep: Int = 0,
    val totalSteps: Int = 4,
    val prefix: String = "أ.",
    val fullName: String = "كريم المنصور",
    val city: String = "القاهرة — مدينة نصر",
    val centerName: String = "أكاديمية المنصور للرياضيات",
    val subject: String = "الرياضيات",
    val selectedGrades: Set<SecondaryGrade> = SecondaryGrade.entries.toSet(),
    val firstGroupName: String = "مجموعة النخبة",
    val firstGroupGrade: SecondaryGrade = SecondaryGrade.GRADE_TWO,
    val firstGroupFee: String = "400",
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
) : ViewModel() {
    private val _uiState = MutableStateFlow(OnboardingUiState())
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
            state.copy(selectedGrades = updated)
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
        sessionRepository.updateTeacherProfile(
            fullName = current.displayTeacherName,
            subject = current.subject,
            identifier = SessionRepository.DEFAULT_TEACHER_PHONE,
        )
        sessionRepository.completeOnboarding()
        _uiState.update { it.copy(isCompleted = true) }
    }
}
