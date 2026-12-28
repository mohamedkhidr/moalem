package com.moalim.app.ui.settings

import androidx.lifecycle.ViewModel
import com.moalim.app.data.preferences.AppLanguage
import com.moalim.app.data.preferences.AppThemeMode
import com.moalim.app.data.preferences.SessionState
import com.moalim.app.data.repository.LanguageRepository
import com.moalim.app.data.repository.SessionRepository
import com.moalim.app.data.repository.ThemeRepository
import com.moalim.app.data.repository.ThemeUiState
import com.moalim.app.domain.model.EducationStage
import com.moalim.app.domain.model.SecondaryGrade
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class SettingsUiState(
    val teacherName: String = SessionRepository.DEFAULT_TEACHER_NAME,
    val teacherSubject: String = SessionRepository.DEFAULT_TEACHER_SUBJECT,
    val teacherIdentifier: String = SessionRepository.DEFAULT_TEACHER_PHONE,
    val supportedGrades: Set<SecondaryGrade> = SecondaryGrade.DEFAULT_SUPPORTED_GRADES,
    val isDarkTheme: Boolean = true,
    val language: AppLanguage = AppLanguage.ARABIC,
    val defaultDurationMinutes: Int = 90,
    val currencyCode: String = "ج.م",
    val classRemindersEnabled: Boolean = true,
    val overdueAlertsEnabled: Boolean = true,
    val qrAudioFeedbackEnabled: Boolean = true,
    val showSavedBanner: Boolean = false,
) {
    val teacherBadge: String
        get() = "$teacherName • $teacherSubject"

    companion object {
        val DURATION_OPTIONS = listOf(60, 90, 120)
        val CURRENCY_OPTIONS = listOf("ج.م", "ر.س", "د.إ")
    }
}

class SettingsViewModel(
    private val themeRepository: ThemeRepository,
    private val sessionRepository: SessionRepository,
    private val languageRepository: LanguageRepository? = null,
) : ViewModel() {
    val themeSource: StateFlow<ThemeUiState> = themeRepository.uiState
    val sessionSource: StateFlow<SessionState> = sessionRepository.sessionState
    val languageSource: StateFlow<AppLanguage>? = languageRepository?.language

    private val _uiState = MutableStateFlow(buildInitialState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    fun refresh() {
        _uiState.update { current ->
            current.copy(
                isDarkTheme = themeRepository.uiState.value.isDarkTheme,
                language = languageRepository?.language?.value ?: current.language,
                supportedGrades = sessionRepository.sessionState.value.supportedGrades
                    .ifEmpty { current.supportedGrades },
            )
        }
    }

    fun toggleSupportedGrade(grade: SecondaryGrade) {
        val current = _uiState.value.supportedGrades
        val updated = if (grade in current && current.size > 1) {
            current - grade
        } else {
            current + grade
        }
        sessionRepository.updateSupportedGrades(updated)
        _uiState.update { it.copy(supportedGrades = updated, showSavedBanner = false) }
    }

    fun toggleSupportedStage(stage: EducationStage) {
        val current = _uiState.value.supportedGrades
        val stageGrades = stage.grades.toSet()
        val allSelected = stageGrades.all { it in current }
        val updated = if (allSelected) {
            val remaining = current - stageGrades
            remaining.ifEmpty { setOf(stage.grades.first()) }
        } else {
            current + stageGrades
        }
        sessionRepository.updateSupportedGrades(updated)
        _uiState.update { it.copy(supportedGrades = updated, showSavedBanner = false) }
    }

    fun setLanguage(language: AppLanguage) {
        languageRepository?.setLanguage(language)
        _uiState.update { it.copy(language = language, showSavedBanner = false) }
    }

    fun setDarkTheme(enabled: Boolean) {
        themeRepository.setThemeMode(if (enabled) AppThemeMode.DARK else AppThemeMode.LIGHT)
        refresh()
    }

    fun toggleTheme() {
        themeRepository.toggleTheme()
        refresh()
    }

    fun onTeacherNameChange(value: String) {
        _uiState.update { it.copy(teacherName = value, showSavedBanner = false) }
    }

    fun onTeacherSubjectChange(value: String) {
        _uiState.update { it.copy(teacherSubject = value, showSavedBanner = false) }
    }

    fun onTeacherIdentifierChange(value: String) {
        _uiState.update { it.copy(teacherIdentifier = value, showSavedBanner = false) }
    }

    fun onDefaultDurationSelected(minutes: Int) {
        _uiState.update { it.copy(defaultDurationMinutes = minutes, showSavedBanner = false) }
    }

    fun onCurrencySelected(currency: String) {
        _uiState.update { it.copy(currencyCode = currency, showSavedBanner = false) }
    }

    fun setClassRemindersEnabled(enabled: Boolean) {
        _uiState.update { it.copy(classRemindersEnabled = enabled, showSavedBanner = false) }
    }

    fun setOverdueAlertsEnabled(enabled: Boolean) {
        _uiState.update { it.copy(overdueAlertsEnabled = enabled, showSavedBanner = false) }
    }

    fun setQrAudioFeedbackEnabled(enabled: Boolean) {
        _uiState.update { it.copy(qrAudioFeedbackEnabled = enabled, showSavedBanner = false) }
    }

    fun saveChanges() {
        val current = _uiState.value
        sessionRepository.updateTeacherProfile(
            fullName = current.teacherName,
            subject = current.teacherSubject,
            identifier = current.teacherIdentifier,
            supportedGrades = current.supportedGrades,
        )
        val persisted = sessionRepository.sessionState.value.teacherProfile
        _uiState.update {
            it.copy(
                teacherName = persisted?.fullName ?: it.teacherName,
                teacherSubject = persisted?.subject ?: it.teacherSubject,
                teacherIdentifier = persisted?.identifier ?: it.teacherIdentifier,
                supportedGrades = sessionRepository.sessionState.value.supportedGrades,
                showSavedBanner = true,
            )
        }
    }

    fun dismissSavedBanner() {
        _uiState.update { it.copy(showSavedBanner = false) }
    }

    private fun buildInitialState(): SettingsUiState {
        val profile = sessionRepository.sessionState.value.teacherProfile
        val name = profile?.fullName?.takeIf { it.isNotBlank() }
            ?: SessionRepository.DEFAULT_TEACHER_NAME
        val subject = profile?.subject?.takeIf { it.isNotBlank() }
            ?: SessionRepository.DEFAULT_TEACHER_SUBJECT
        val identifier = profile?.identifier?.takeIf { it.isNotBlank() }
            ?: SessionRepository.DEFAULT_TEACHER_PHONE
        return SettingsUiState(
            teacherName = name,
            teacherSubject = subject,
            teacherIdentifier = identifier,
            supportedGrades = sessionRepository.sessionState.value.supportedGrades
                .ifEmpty { SecondaryGrade.DEFAULT_SUPPORTED_GRADES },
            isDarkTheme = themeRepository.uiState.value.isDarkTheme,
            language = languageRepository?.language?.value ?: AppLanguage.ARABIC,
        )
    }
}
