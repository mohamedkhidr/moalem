package com.moalim.app.data.preferences

import platform.Foundation.NSUserDefaults

class IosSessionPreferences : SessionPreferences {
    private val defaults: NSUserDefaults = NSUserDefaults.standardUserDefaults

    override fun loadSession(): SessionState {
        val onboardingCompleted = defaults.boolForKey(SessionPreferences.KEY_ONBOARDING_COMPLETED)
        val isAuthenticated = defaults.boolForKey(SessionPreferences.KEY_IS_AUTHENTICATED)
        val name = defaults.stringForKey(SessionPreferences.KEY_TEACHER_NAME)
        val subject = defaults.stringForKey(SessionPreferences.KEY_TEACHER_SUBJECT)
        val identifier = defaults.stringForKey(SessionPreferences.KEY_TEACHER_IDENTIFIER)

        val profile = if (!name.isNullOrBlank() && !subject.isNullOrBlank()) {
            TeacherProfile(
                fullName = name,
                subject = subject,
                identifier = identifier.orEmpty(),
            )
        } else {
            null
        }

        return SessionState(
            hasCompletedOnboarding = onboardingCompleted,
            isAuthenticated = isAuthenticated,
            teacherProfile = profile,
        )
    }

    override fun setOnboardingCompleted(completed: Boolean) {
        defaults.setBool(completed, forKey = SessionPreferences.KEY_ONBOARDING_COMPLETED)
    }

    override fun saveAuthenticatedSession(profile: TeacherProfile) {
        defaults.setBool(true, forKey = SessionPreferences.KEY_ONBOARDING_COMPLETED)
        defaults.setBool(true, forKey = SessionPreferences.KEY_IS_AUTHENTICATED)
        defaults.setObject(profile.fullName, forKey = SessionPreferences.KEY_TEACHER_NAME)
        defaults.setObject(profile.subject, forKey = SessionPreferences.KEY_TEACHER_SUBJECT)
        defaults.setObject(profile.identifier, forKey = SessionPreferences.KEY_TEACHER_IDENTIFIER)
    }

    override fun clearAuthenticatedSession() {
        defaults.setBool(false, forKey = SessionPreferences.KEY_IS_AUTHENTICATED)
    }
}
