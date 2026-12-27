package com.moalim.app.data.repository

import com.moalim.app.data.preferences.AppThemeMode
import com.moalim.app.data.preferences.ThemePreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class ThemeUiState(
    val themeMode: AppThemeMode = AppThemeMode.DARK,
) {
    val isDarkTheme: Boolean
        get() = themeMode == AppThemeMode.DARK
}

class ThemeRepository(
    private val themePreferences: ThemePreferences,
) {
    private val _uiState = MutableStateFlow(
        ThemeUiState(themeMode = themePreferences.getThemeMode()),
    )
    val uiState: StateFlow<ThemeUiState> = _uiState.asStateFlow()

    fun setThemeMode(mode: AppThemeMode) {
        themePreferences.setThemeMode(mode)
        _uiState.value = ThemeUiState(themeMode = mode)
    }

    fun toggleTheme() {
        val next = if (_uiState.value.isDarkTheme) AppThemeMode.LIGHT else AppThemeMode.DARK
        setThemeMode(next)
    }
}
