package com.moalim.app.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import com.moalim.app.data.preferences.AppLanguage
import java.util.Locale

@Composable
actual fun ProvideAppLocale(
    language: AppLanguage,
    content: @Composable () -> Unit,
) {
    Locale.setDefault(Locale.forLanguageTag(language.isoCode))
    key(language) {
        content()
    }
}
