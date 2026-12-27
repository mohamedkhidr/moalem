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
        title = "مُعلّم",
        state = rememberWindowState(width = 1200.dp, height = 780.dp),
    ) {
        App()
    }
}
