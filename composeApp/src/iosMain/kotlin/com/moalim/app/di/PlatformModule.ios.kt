package com.moalim.app.di

import com.moalim.app.data.preferences.IosLanguagePreferences
import com.moalim.app.data.preferences.IosSessionPreferences
import com.moalim.app.data.preferences.IosThemePreferences
import com.moalim.app.data.preferences.LanguagePreferences
import com.moalim.app.data.preferences.SessionPreferences
import com.moalim.app.data.preferences.ThemePreferences
import org.koin.core.module.Module
import org.koin.dsl.module

actual val platformModule: Module = module {
    single<ThemePreferences> { IosThemePreferences() }
    single<LanguagePreferences> { IosLanguagePreferences() }
    single<SessionPreferences> { IosSessionPreferences() }
}
