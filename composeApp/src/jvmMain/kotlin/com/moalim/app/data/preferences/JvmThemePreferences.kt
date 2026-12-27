package com.moalim.app.data.preferences

import java.util.prefs.Preferences

class JvmThemePreferences : ThemePreferences {
    private val prefs: Preferences = Preferences.userRoot().node(PREFS_NODE)

    override fun getThemeMode(): AppThemeMode =
        AppThemeMode.fromStorageValue(prefs.get(AppThemeMode.KEY_MOALLEM_THEME, null))

    override fun setThemeMode(mode: AppThemeMode) {
        prefs.put(AppThemeMode.KEY_MOALLEM_THEME, mode.storageValue)
        prefs.flush()
    }

    private companion object {
        const val PREFS_NODE = "com/moalim/app"
    }
}
