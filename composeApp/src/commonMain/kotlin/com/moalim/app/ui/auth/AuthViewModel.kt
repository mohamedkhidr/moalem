package com.moalim.app.ui.auth

import androidx.lifecycle.ViewModel
import com.moalim.app.data.repository.SessionRepository
import com.moalim.app.domain.model.EducationStage
import com.moalim.app.domain.model.SecondaryGrade
import com.moalim.app.domain.validation.AuthValidator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

enum class AuthMode {
    LOGIN,
    REGISTER,
}

data class AuthUiState(
    val mode: AuthMode = AuthMode.LOGIN,
    val fullName: String = "",
    val subject: String = "",
    val identifier: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val supportedGrades: Set<SecondaryGrade> = SecondaryGrade.DEFAULT_SUPPORTED_GRADES,
    val isPasswordVisible: Boolean = false,
    val fullNameError: String? = null,
    val subjectError: String? = null,
    val identifierError: String? = null,
    val passwordError: String? = null,
    val confirmPasswordError: String? = null,
    val isAuthenticated: Boolean = false,
)

class AuthViewModel(
    private val sessionRepository: SessionRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow(
        AuthUiState(
            supportedGrades = sessionRepository.sessionState.value.supportedGrades
                .ifEmpty { SecondaryGrade.DEFAULT_SUPPORTED_GRADES },
        ),
    )
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun switchMode(mode: AuthMode) {
        _uiState.update { state ->
            if (state.mode == mode) {
                state
            } else {
                state.copy(
                    mode = mode,
                    fullNameError = null,
                    subjectError = null,
                    identifierError = null,
                    passwordError = null,
                    confirmPasswordError = null,
                )
            }
        }
    }

    fun onFullNameChange(value: String) {
        _uiState.update { it.copy(fullName = value, fullNameError = null) }
    }

    fun onSubjectChange(value: String) {
        _uiState.update { it.copy(subject = value, subjectError = null) }
    }

    fun onIdentifierChange(value: String) {
        _uiState.update { it.copy(identifier = value, identifierError = null) }
    }

    fun onPasswordChange(value: String) {
        _uiState.update { it.copy(password = value, passwordError = null) }
    }

    fun onConfirmPasswordChange(value: String) {
        _uiState.update { it.copy(confirmPassword = value, confirmPasswordError = null) }
    }

    fun togglePasswordVisibility() {
        _uiState.update { it.copy(isPasswordVisible = !it.isPasswordVisible) }
    }

    fun toggleSupportedGrade(grade: SecondaryGrade) {
        _uiState.update { state ->
            val updated = if (grade in state.supportedGrades && state.supportedGrades.size > 1) {
                state.supportedGrades - grade
            } else {
                state.supportedGrades + grade
            }
            state.copy(supportedGrades = updated)
        }
    }

    fun toggleSupportedStage(stage: EducationStage) {
        _uiState.update { state ->
            val stageGrades = stage.grades.toSet()
            val allSelected = stageGrades.all { it in state.supportedGrades }
            val updated = if (allSelected) {
                val remaining = state.supportedGrades - stageGrades
                remaining.ifEmpty { setOf(stage.grades.first()) }
            } else {
                state.supportedGrades + stageGrades
            }
            state.copy(supportedGrades = updated)
        }
    }

    fun submit(): Boolean {
        val current = _uiState.value
        val identifierError = AuthValidator.validateIdentifier(current.identifier)
        val passwordError = AuthValidator.validatePassword(current.password)

        return when (current.mode) {
            AuthMode.LOGIN -> {
                if (identifierError != null || passwordError != null) {
                    _uiState.update {
                        it.copy(
                            identifierError = identifierError,
                            passwordError = passwordError,
                        )
                    }
                    false
                } else {
                    sessionRepository.login(identifier = current.identifier)
                    _uiState.update { it.copy(isAuthenticated = true) }
                    true
                }
            }

            AuthMode.REGISTER -> {
                val fullNameError = AuthValidator.validateFullName(current.fullName)
                val subjectError = AuthValidator.validateSubject(current.subject)
                val confirmPasswordError = AuthValidator.validateConfirmPassword(
                    password = current.password,
                    confirmPassword = current.confirmPassword,
                )

                val hasErrors = listOf(
                    fullNameError,
                    subjectError,
                    identifierError,
                    passwordError,
                    confirmPasswordError,
                ).any { it != null }

                if (hasErrors) {
                    _uiState.update {
                        it.copy(
                            fullNameError = fullNameError,
                            subjectError = subjectError,
                            identifierError = identifierError,
                            passwordError = passwordError,
                            confirmPasswordError = confirmPasswordError,
                        )
                    }
                    false
                } else {
                    sessionRepository.register(
                        fullName = current.fullName,
                        subject = current.subject,
                        identifier = current.identifier,
                        supportedGrades = current.supportedGrades,
                    )
                    _uiState.update { it.copy(isAuthenticated = true) }
                    true
                }
            }
        }
    }
}
