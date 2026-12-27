package com.moalim.app.ui.theme

import android.content.res.Configuration
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import com.moalim.app.data.preferences.AppLanguage
import java.util.Locale

@Composable
actual fun ProvideAppLocale(
    language: AppLanguage,
    content: @Composable () -> Unit,
) {
    val baseConfig = LocalConfiguration.current
    val locale = remember(language) { Locale.forLanguageTag(language.isoCode) }
    Locale.setDefault(locale)

    val localizedConfig = remember(baseConfig, locale) {
        Configuration(baseConfig).apply {
            setLocale(locale)
            setLayoutDirection(locale)
        }
    }

    CompositionLocalProvider(LocalConfiguration provides localizedConfig) {
        key(language) {
            content()
        }
    }
}
