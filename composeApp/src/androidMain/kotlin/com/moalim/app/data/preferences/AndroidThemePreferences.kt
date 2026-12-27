package com.moalim.app.data.preferences

import android.content.Context

class AndroidThemePreferences(
    context: Context,
) : ThemePreferences {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    override fun getThemeMode(): AppThemeMode =
        AppThemeMode.fromStorageValue(prefs.getString(AppThemeMode.KEY_MOALLEM_THEME, null))

    override fun setThemeMode(mode: AppThemeMode) {
        prefs.edit().putString(AppThemeMode.KEY_MOALLEM_THEME, mode.storageValue).apply()
    }

    private companion object {
        const val PREFS_NAME = "moallem_prefs"
    }
}
