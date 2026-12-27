package com.moalim.app.data.repository

import com.moalim.app.data.preferences.SessionPreferences
import com.moalim.app.data.preferences.SessionState
import com.moalim.app.data.preferences.TeacherProfile
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class SessionRepository(
    private val sessionPreferences: SessionPreferences,
) {
    private val _sessionState = MutableStateFlow(sessionPreferences.loadSession())
    val sessionState: StateFlow<SessionState> = _sessionState.asStateFlow()

    fun completeOnboarding() {
        sessionPreferences.setOnboardingCompleted(true)
        _sessionState.update { it.copy(hasCompletedOnboarding = true) }
    }

    fun login(identifier: String) {
        val existing = _sessionState.value.teacherProfile
        val profile = TeacherProfile(
            fullName = existing?.fullName?.takeIf { it.isNotBlank() } ?: DEFAULT_TEACHER_NAME,
            subject = existing?.subject?.takeIf { it.isNotBlank() } ?: DEFAULT_TEACHER_SUBJECT,
            identifier = identifier.trim(),
        )
        sessionPreferences.saveAuthenticatedSession(profile)
        _sessionState.value = SessionState(
            hasCompletedOnboarding = true,
            isAuthenticated = true,
            teacherProfile = profile,
        )
    }

    fun register(
        fullName: String,
        subject: String,
        identifier: String,
    ) {
        val profile = TeacherProfile(
            fullName = fullName.trim(),
            subject = subject.trim(),
            identifier = identifier.trim(),
        )
        sessionPreferences.saveAuthenticatedSession(profile)
        _sessionState.value = SessionState(
            hasCompletedOnboarding = true,
            isAuthenticated = true,
            teacherProfile = profile,
        )
    }

    fun updateTeacherProfile(
        fullName: String,
        subject: String,
        identifier: String,
    ) {
        val current = _sessionState.value
        val existing = current.teacherProfile
        val updated = TeacherProfile(
            fullName = fullName.trim().ifEmpty { existing?.fullName ?: DEFAULT_TEACHER_NAME },
            subject = subject.trim().ifEmpty { existing?.subject ?: DEFAULT_TEACHER_SUBJECT },
            identifier = identifier.trim().ifEmpty { existing?.identifier ?: DEFAULT_TEACHER_PHONE },
        )
        if (current.isAuthenticated) {
            sessionPreferences.saveAuthenticatedSession(updated)
        }
        _sessionState.update { it.copy(teacherProfile = updated) }
    }

    fun signOut() {
        sessionPreferences.clearAuthenticatedSession()
        _sessionState.update { current ->
            current.copy(
                hasCompletedOnboarding = true,
                isAuthenticated = false,
            )
        }
    }

    companion object {
        const val DEFAULT_TEACHER_NAME = "أ. كريم المنصور"
        const val DEFAULT_TEACHER_SUBJECT = "رياضيات"
        const val DEFAULT_TEACHER_PHONE = "01012345678"
    }
}
