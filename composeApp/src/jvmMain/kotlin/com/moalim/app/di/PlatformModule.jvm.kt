package com.moalim.app.di

import org.koin.core.module.Module
import org.koin.dsl.module

actual val platformModule: Module = module {
    // Register Desktop (JVM)-specific dependencies here
}
