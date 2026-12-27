package com.moalim.app.data.repository

import com.moalim.app.data.preferences.AppLanguage
import com.moalim.app.data.preferences.LanguagePreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class LanguageRepository(
    private val preferences: LanguagePreferences,
) {
    private val _language = MutableStateFlow(preferences.getLanguage())
    val language: StateFlow<AppLanguage> = _language.asStateFlow()

    fun setLanguage(language: AppLanguage) {
        preferences.setLanguage(language)
        _language.value = language
    }
}
