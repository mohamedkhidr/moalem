package com.moalim.app.data.preferences

data class TeacherProfile(
    val fullName: String,
    val subject: String,
    val identifier: String,
) {
    val badgeLabel: String
        get() = "$fullName • $subject"
}

data class SessionState(
    val hasCompletedOnboarding: Boolean = false,
    val isAuthenticated: Boolean = false,
    val teacherProfile: TeacherProfile? = null,
)

interface SessionPreferences {
    fun loadSession(): SessionState
    fun setOnboardingCompleted(completed: Boolean)
    fun saveAuthenticatedSession(profile: TeacherProfile)
    fun clearAuthenticatedSession()

    companion object {
        const val KEY_ONBOARDING_COMPLETED = "moallem_onboarding_completed"
        const val KEY_IS_AUTHENTICATED = "moallem_authenticated"
        const val KEY_TEACHER_NAME = "moallem_teacher_name"
        const val KEY_TEACHER_SUBJECT = "moallem_teacher_subject"
        const val KEY_TEACHER_IDENTIFIER = "moallem_teacher_identifier"
    }
}
