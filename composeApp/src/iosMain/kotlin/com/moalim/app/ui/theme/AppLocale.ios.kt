package com.moalim.app.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import com.moalim.app.data.preferences.AppLanguage
import platform.Foundation.NSUserDefaults

@Composable
actual fun ProvideAppLocale(
    language: AppLanguage,
    content: @Composable () -> Unit,
) {
    NSUserDefaults.standardUserDefaults.setObject(
        listOf(language.isoCode),
        forKey = "AppleLanguages",
    )
    key(language) {
        content()
    }
}
