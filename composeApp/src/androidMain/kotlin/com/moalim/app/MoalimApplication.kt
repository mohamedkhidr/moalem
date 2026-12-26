package com.moalim.app

import android.app.Application
import com.moalim.app.di.initKoin
import org.koin.android.ext.koin.androidContext

class MoalimApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        initKoin {
            androidContext(this@MoalimApplication)
        }
    }
}
