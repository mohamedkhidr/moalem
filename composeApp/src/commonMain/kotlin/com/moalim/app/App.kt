package com.moalim.app

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.moalim.app.ui.shell.MoallemShell
import com.moalim.app.ui.theme.MoallemTheme
import com.moalim.app.ui.theme.ThemeViewModel
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun App(
    onThemeChanged: (isDarkTheme: Boolean) -> Unit = {},
    themeViewModel: ThemeViewModel = koinViewModel(),
) {
    val themeUiState by themeViewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(themeUiState.isDarkTheme) {
        onThemeChanged(themeUiState.isDarkTheme)
    }

    MoallemTheme(darkTheme = themeUiState.isDarkTheme) {
        MoallemShell(
            isDarkTheme = themeUiState.isDarkTheme,
            onToggleTheme = themeViewModel::toggleTheme,
        )
    }
}
