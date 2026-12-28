package com.moalim.app.data.preferences

import android.content.Context
import com.moalim.app.domain.model.SecondaryGrade

class AndroidSessionPreferences(
    context: Context,
) : SessionPreferences {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    override fun loadSession(): SessionState {
        val onboardingCompleted = prefs.getBoolean(SessionPreferences.KEY_ONBOARDING_COMPLETED, false)
        val isAuthenticated = prefs.getBoolean(SessionPreferences.KEY_IS_AUTHENTICATED, false)
        val name = prefs.getString(SessionPreferences.KEY_TEACHER_NAME, null)
        val subject = prefs.getString(SessionPreferences.KEY_TEACHER_SUBJECT, null)
        val identifier = prefs.getString(SessionPreferences.KEY_TEACHER_IDENTIFIER, null)
        val supportedGrades = SecondaryGrade.deserialize(
            prefs.getString(SessionPreferences.KEY_SUPPORTED_GRADES, null),
        )

        val profile = if (!name.isNullOrBlank() && !subject.isNullOrBlank()) {
            TeacherProfile(
                fullName = name,
                subject = subject,
                identifier = identifier.orEmpty(),
                supportedGrades = supportedGrades,
            )
        } else {
            null
        }

        return SessionState(
            hasCompletedOnboarding = onboardingCompleted,
            isAuthenticated = isAuthenticated,
            teacherProfile = profile,
            supportedGrades = supportedGrades,
        )
    }

    override fun setOnboardingCompleted(completed: Boolean) {
        prefs.edit()
            .putBoolean(SessionPreferences.KEY_ONBOARDING_COMPLETED, completed)
            .apply()
    }

    override fun saveAuthenticatedSession(profile: TeacherProfile) {
        prefs.edit()
            .putBoolean(SessionPreferences.KEY_ONBOARDING_COMPLETED, true)
            .putBoolean(SessionPreferences.KEY_IS_AUTHENTICATED, true)
            .putString(SessionPreferences.KEY_TEACHER_NAME, profile.fullName)
            .putString(SessionPreferences.KEY_TEACHER_SUBJECT, profile.subject)
            .putString(SessionPreferences.KEY_TEACHER_IDENTIFIER, profile.identifier)
            .putString(
                SessionPreferences.KEY_SUPPORTED_GRADES,
                SecondaryGrade.serialize(profile.supportedGrades),
            )
            .apply()
    }

    override fun saveSupportedGrades(grades: Set<SecondaryGrade>) {
        prefs.edit()
            .putString(
                SessionPreferences.KEY_SUPPORTED_GRADES,
                SecondaryGrade.serialize(grades),
            )
            .apply()
    }

    override fun clearAuthenticatedSession() {
        prefs.edit()
            .putBoolean(SessionPreferences.KEY_IS_AUTHENTICATED, false)
            .apply()
    }

    private companion object {
        const val PREFS_NAME = "moallem_prefs"
    }
}
