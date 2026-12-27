package com.moalim.app.di

import com.moalim.app.data.preferences.IosSessionPreferences
import com.moalim.app.data.preferences.IosThemePreferences
import com.moalim.app.data.preferences.SessionPreferences
import com.moalim.app.data.preferences.ThemePreferences
import org.koin.core.module.Module
import org.koin.dsl.module

actual val platformModule: Module = module {
    single<ThemePreferences> { IosThemePreferences() }
    single<SessionPreferences> { IosSessionPreferences() }
}
