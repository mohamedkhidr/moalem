package com.moalim.app.data.preferences

import android.content.Context

class AndroidLanguagePreferences(
    context: Context,
) : LanguagePreferences {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    override fun getLanguage(): AppLanguage =
        AppLanguage.fromStorageValue(prefs.getString(AppLanguage.KEY_MOALLEM_LANGUAGE, null))

    override fun setLanguage(language: AppLanguage) {
        prefs.edit().putString(AppLanguage.KEY_MOALLEM_LANGUAGE, language.storageValue).apply()
    }

    private companion object {
        const val PREFS_NAME = "moallem_prefs"
    }
}
