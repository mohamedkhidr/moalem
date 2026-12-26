package com.moalim.app

import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import com.moalim.app.di.initKoin

fun main() = application {
    initKoin()
    Window(
        onCloseRequest = ::exitApplication,
        title = "Moalim",
        state = rememberWindowState(width = 960.dp, height = 680.dp),
    ) {
        App()
    }
}
