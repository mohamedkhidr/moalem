package com.moalim.app.data.preferences

import com.moalim.app.domain.model.SecondaryGrade
import java.util.prefs.Preferences

class JvmSessionPreferences : SessionPreferences {
    private val prefs: Preferences = Preferences.userRoot().node(PREFS_NODE)

    override fun loadSession(): SessionState {
        val onboardingCompleted = prefs.getBoolean(SessionPreferences.KEY_ONBOARDING_COMPLETED, false)
        val isAuthenticated = prefs.getBoolean(SessionPreferences.KEY_IS_AUTHENTICATED, false)
        val name = prefs.get(SessionPreferences.KEY_TEACHER_NAME, null)
        val subject = prefs.get(SessionPreferences.KEY_TEACHER_SUBJECT, null)
        val identifier = prefs.get(SessionPreferences.KEY_TEACHER_IDENTIFIER, null)
        val supportedGrades = SecondaryGrade.deserialize(
            prefs.get(SessionPreferences.KEY_SUPPORTED_GRADES, null),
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
        prefs.putBoolean(SessionPreferences.KEY_ONBOARDING_COMPLETED, completed)
        prefs.flush()
    }

    override fun saveAuthenticatedSession(profile: TeacherProfile) {
        prefs.putBoolean(SessionPreferences.KEY_ONBOARDING_COMPLETED, true)
        prefs.putBoolean(SessionPreferences.KEY_IS_AUTHENTICATED, true)
        prefs.put(SessionPreferences.KEY_TEACHER_NAME, profile.fullName)
        prefs.put(SessionPreferences.KEY_TEACHER_SUBJECT, profile.subject)
        prefs.put(SessionPreferences.KEY_TEACHER_IDENTIFIER, profile.identifier)
        prefs.put(
            SessionPreferences.KEY_SUPPORTED_GRADES,
            SecondaryGrade.serialize(profile.supportedGrades),
        )
        prefs.flush()
    }

    override fun saveSupportedGrades(grades: Set<SecondaryGrade>) {
        prefs.put(
            SessionPreferences.KEY_SUPPORTED_GRADES,
            SecondaryGrade.serialize(grades),
        )
        prefs.flush()
    }

    override fun clearAuthenticatedSession() {
        prefs.putBoolean(SessionPreferences.KEY_IS_AUTHENTICATED, false)
        prefs.flush()
    }

    private companion object {
        const val PREFS_NODE = "com/moalim/app"
    }
}
