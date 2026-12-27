package com.moalim.app.data.preferences

enum class AppThemeMode(val storageValue: String) {
    DARK("dark"),
    LIGHT("light"),
    ;

    companion object {
        const val KEY_MOALLEM_THEME = "moallem_theme"

        fun fromStorageValue(value: String?): AppThemeMode =
            if (value == LIGHT.storageValue) LIGHT else DARK
    }
}

interface ThemePreferences {
    fun getThemeMode(): AppThemeMode
    fun setThemeMode(mode: AppThemeMode)
}
