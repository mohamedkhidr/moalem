package com.moalim.app.di

import com.moalim.app.data.preferences.AndroidSessionPreferences
import com.moalim.app.data.preferences.AndroidThemePreferences
import com.moalim.app.data.preferences.SessionPreferences
import com.moalim.app.data.preferences.ThemePreferences
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.Module
import org.koin.dsl.module

actual val platformModule: Module = module {
    single<ThemePreferences> { AndroidThemePreferences(androidContext()) }
    single<SessionPreferences> { AndroidSessionPreferences(androidContext()) }
}
