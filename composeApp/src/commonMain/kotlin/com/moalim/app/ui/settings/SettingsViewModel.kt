package com.moalim.app.ui.settings

import androidx.lifecycle.ViewModel
import com.moalim.app.data.preferences.AppThemeMode
import com.moalim.app.data.preferences.SessionState
import com.moalim.app.data.repository.SessionRepository
import com.moalim.app.data.repository.ThemeRepository
import com.moalim.app.data.repository.ThemeUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class SettingsUiState(
    val teacherName: String = SessionRepository.DEFAULT_TEACHER_NAME,
    val teacherSubject: String = SessionRepository.DEFAULT_TEACHER_SUBJECT,
    val teacherIdentifier: String = "",
    val isDarkTheme: Boolean = true,
    val classRemindersEnabled: Boolean = true,
    val overdueAlertsEnabled: Boolean = true,
    val qrAudioFeedbackEnabled: Boolean = true,
) {
    val teacherBadge: String
        get() = "$teacherName • $teacherSubject"
}

class SettingsViewModel(
    private val themeRepository: ThemeRepository,
    private val sessionRepository: SessionRepository,
) : ViewModel() {
    val themeSource: StateFlow<ThemeUiState> = themeRepository.uiState
    val sessionSource: StateFlow<SessionState> = sessionRepository.sessionState

    private val _uiState = MutableStateFlow(buildState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    fun refresh() {
        val current = _uiState.value
        _uiState.value = buildState(
            classRemindersEnabled = current.classRemindersEnabled,
            overdueAlertsEnabled = current.overdueAlertsEnabled,
            qrAudioFeedbackEnabled = current.qrAudioFeedbackEnabled,
        )
    }

    fun setDarkTheme(enabled: Boolean) {
        themeRepository.setThemeMode(if (enabled) AppThemeMode.DARK else AppThemeMode.LIGHT)
        refresh()
    }

    fun toggleTheme() {
        themeRepository.toggleTheme()
        refresh()
    }

    fun setClassRemindersEnabled(enabled: Boolean) {
        _uiState.update { it.copy(classRemindersEnabled = enabled) }
    }

    fun setOverdueAlertsEnabled(enabled: Boolean) {
        _uiState.update { it.copy(overdueAlertsEnabled = enabled) }
    }

    fun setQrAudioFeedbackEnabled(enabled: Boolean) {
        _uiState.update { it.copy(qrAudioFeedbackEnabled = enabled) }
    }

    private fun buildState(
        classRemindersEnabled: Boolean = true,
        overdueAlertsEnabled: Boolean = true,
        qrAudioFeedbackEnabled: Boolean = true,
    ): SettingsUiState {
        val profile = sessionRepository.sessionState.value.teacherProfile
        val name = profile?.fullName?.takeIf { it.isNotBlank() }
            ?: SessionRepository.DEFAULT_TEACHER_NAME
        val subject = profile?.subject?.takeIf { it.isNotBlank() }
            ?: SessionRepository.DEFAULT_TEACHER_SUBJECT
        return SettingsUiState(
            teacherName = name,
            teacherSubject = subject,
            teacherIdentifier = profile?.identifier.orEmpty(),
            isDarkTheme = themeRepository.uiState.value.isDarkTheme,
            classRemindersEnabled = classRemindersEnabled,
            overdueAlertsEnabled = overdueAlertsEnabled,
            qrAudioFeedbackEnabled = qrAudioFeedbackEnabled,
        )
    }
}
