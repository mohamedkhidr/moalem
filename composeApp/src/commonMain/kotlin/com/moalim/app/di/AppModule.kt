package com.moalim.app.di

import com.moalim.app.Platform
import com.moalim.app.data.network.createHttpClient
import com.moalim.app.data.repository.SessionRepository
import com.moalim.app.data.repository.ThemeRepository
import com.moalim.app.getPlatform
import com.moalim.app.ui.auth.AuthViewModel
import com.moalim.app.ui.onboarding.OnboardingViewModel
import com.moalim.app.ui.theme.ThemeViewModel
import org.koin.core.context.GlobalContext
import org.koin.core.context.startKoin
import org.koin.core.module.Module
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.KoinAppDeclaration
import org.koin.dsl.module

expect val platformModule: Module

val sharedModule: Module = module {
    single<Platform> { getPlatform() }
    single { createHttpClient() }
    singleOf(::ThemeRepository)
    singleOf(::SessionRepository)
    viewModelOf(::ThemeViewModel)
    viewModelOf(::OnboardingViewModel)
    viewModelOf(::AuthViewModel)
}

fun initKoin(appDeclaration: KoinAppDeclaration = {}) {
    if (GlobalContext.getOrNull() != null) return
    startKoin {
        appDeclaration()
        modules(sharedModule, platformModule)
    }
}
