package com.moalim.app.ui.theme

import androidx.lifecycle.ViewModel
import com.moalim.app.data.preferences.AppThemeMode
import com.moalim.app.data.repository.ThemeRepository
import com.moalim.app.data.repository.ThemeUiState
import kotlinx.coroutines.flow.StateFlow

class ThemeViewModel(
    private val themeRepository: ThemeRepository,
) : ViewModel() {
    val uiState: StateFlow<ThemeUiState> = themeRepository.uiState

    fun toggleTheme() {
        themeRepository.toggleTheme()
    }

    fun setThemeMode(mode: AppThemeMode) {
        themeRepository.setThemeMode(mode)
    }
}
