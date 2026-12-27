package com.moalim.app.data.preferences

import java.util.prefs.Preferences

class JvmLanguagePreferences : LanguagePreferences {
    private val prefs: Preferences = Preferences.userRoot().node(PREFS_NODE)

    override fun getLanguage(): AppLanguage =
        AppLanguage.fromStorageValue(prefs.get(AppLanguage.KEY_MOALLEM_LANGUAGE, null))

    override fun setLanguage(language: AppLanguage) {
        prefs.put(AppLanguage.KEY_MOALLEM_LANGUAGE, language.storageValue)
        prefs.flush()
    }

    private companion object {
        const val PREFS_NODE = "com/moalim/app"
    }
}
