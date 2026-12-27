package com.moalim.app.ui.onboarding

import androidx.lifecycle.ViewModel
import com.moalim.app.data.repository.SessionRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class OnboardingUiState(
    val currentStep: Int = 0,
    val totalSteps: Int = 3,
    val isCompleted: Boolean = false,
) {
    val isFirstStep: Boolean
        get() = currentStep == 0

    val isLastStep: Boolean
        get() = currentStep == totalSteps - 1
}

class OnboardingViewModel(
    private val sessionRepository: SessionRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow(OnboardingUiState())
    val uiState: StateFlow<OnboardingUiState> = _uiState.asStateFlow()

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
        complete()
    }

    fun complete() {
        sessionRepository.completeOnboarding()
        _uiState.update { it.copy(isCompleted = true) }
    }
}
