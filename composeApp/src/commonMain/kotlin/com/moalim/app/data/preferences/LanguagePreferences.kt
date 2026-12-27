package com.moalim.app.data.preferences

import androidx.compose.ui.unit.LayoutDirection

enum class AppLanguage(
    val storageValue: String,
    val isoCode: String,
    val nativeLabel: String,
) {
    ARABIC(storageValue = "ar", isoCode = "ar", nativeLabel = "العربية"),
    ENGLISH(storageValue = "en", isoCode = "en", nativeLabel = "English"),
    ;

    val layoutDirection: LayoutDirection
        get() = if (this == ARABIC) LayoutDirection.Rtl else LayoutDirection.Ltr

    companion object {
        const val KEY_MOALLEM_LANGUAGE = "moallem_language"

        fun fromStorageValue(value: String?): AppLanguage =
            if (value == ENGLISH.storageValue) ENGLISH else ARABIC
    }
}

interface LanguagePreferences {
    fun getLanguage(): AppLanguage
    fun setLanguage(language: AppLanguage)
}
