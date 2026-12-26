package com.moalim.app

import androidx.compose.ui.window.ComposeUIViewController
import com.moalim.app.di.initKoin
import platform.UIKit.UIViewController

fun MainViewController(): UIViewController = ComposeUIViewController(
    configure = {
        initKoin()
    },
) {
    App()
}
