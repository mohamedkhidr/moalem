package com.moalim.app.ui.theme

import androidx.compose.runtime.Composable
import com.moalim.app.data.preferences.AppLanguage

/**
 * Applies the selected [AppLanguage] to the host platform's locale configuration so Compose
 * Multiplatform `stringResource` and `painterResource` resolve immediately at runtime.
 */
@Composable
expect fun ProvideAppLocale(
    language: AppLanguage,
    content: @Composable () -> Unit,
)
