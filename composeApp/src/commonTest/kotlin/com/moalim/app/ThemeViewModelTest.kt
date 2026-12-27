package com.moalim.app

import com.moalim.app.data.preferences.AppThemeMode
import com.moalim.app.data.preferences.ThemePreferences
import com.moalim.app.data.repository.ThemeRepository
import com.moalim.app.ui.theme.ThemeViewModel
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ThemeViewModelTest {

    private class FakeThemePreferences(
        initialRawValue: String? = null,
    ) : ThemePreferences {
        var storedRawValue: String? = initialRawValue

        override fun getThemeMode(): AppThemeMode =
            AppThemeMode.fromStorageValue(storedRawValue)

        override fun setThemeMode(mode: AppThemeMode) {
            storedRawValue = mode.storageValue
        }
    }

    @Test
    fun defaultsToDarkThemeWhenNoPreferenceIsSaved() {
        val prefs = FakeThemePreferences(initialRawValue = null)
        val viewModel = ThemeViewModel(ThemeRepository(prefs))

        assertEquals(AppThemeMode.DARK, viewModel.uiState.value.themeMode)
        assertTrue(viewModel.uiState.value.isDarkTheme)
    }

    @Test
    fun togglingToLightPersistsLightAndSurvivesRestart() {
        val prefs = FakeThemePreferences()
        val initialViewModel = ThemeViewModel(ThemeRepository(prefs))

        initialViewModel.toggleTheme()

        assertEquals(AppThemeMode.LIGHT, initialViewModel.uiState.value.themeMode)
        assertFalse(initialViewModel.uiState.value.isDarkTheme)
        assertEquals("light", prefs.storedRawValue)

        // Simulate app restart with the same backing store
        val restartedViewModel = ThemeViewModel(ThemeRepository(prefs))
        assertEquals(AppThemeMode.LIGHT, restartedViewModel.uiState.value.themeMode)
        assertFalse(restartedViewModel.uiState.value.isDarkTheme)
    }

    @Test
    fun togglingBackToDarkPersistsDark() {
        val prefs = FakeThemePreferences(initialRawValue = "light")
        val viewModel = ThemeViewModel(ThemeRepository(prefs))

        assertFalse(viewModel.uiState.value.isDarkTheme)

        viewModel.toggleTheme()

        assertEquals(AppThemeMode.DARK, viewModel.uiState.value.themeMode)
        assertTrue(viewModel.uiState.value.isDarkTheme)
        assertEquals("dark", prefs.storedRawValue)
    }

    @Test
    fun unknownStoredValueFallsBackToDark() {
        assertEquals(AppThemeMode.DARK, AppThemeMode.fromStorageValue("unexpected"))
        assertEquals(AppThemeMode.DARK, AppThemeMode.fromStorageValue(""))
        assertEquals(AppThemeMode.DARK, AppThemeMode.fromStorageValue(null))
        assertEquals(AppThemeMode.LIGHT, AppThemeMode.fromStorageValue("light"))
    }
}
