package com.moalim.app.di

import com.moalim.app.data.preferences.JvmThemePreferences
import com.moalim.app.data.preferences.ThemePreferences
import org.koin.core.module.Module
import org.koin.dsl.module

actual val platformModule: Module = module {
    single<ThemePreferences> { JvmThemePreferences() }
}
