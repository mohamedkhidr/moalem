package com.moalim.app

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.moalim.app.data.repository.ThemeRepository
import org.koin.core.context.GlobalContext

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        val initialIsDark = GlobalContext.getOrNull()
            ?.get<ThemeRepository>()
            ?.uiState
            ?.value
            ?.isDarkTheme
            ?: true

        applySystemBarStyle(isDarkTheme = initialIsDark)
        super.onCreate(savedInstanceState)

        setContent {
            App(
                onThemeChanged = { isDark ->
                    applySystemBarStyle(isDarkTheme = isDark)
                },
            )
        }
    }

    private fun applySystemBarStyle(isDarkTheme: Boolean) {
        val barStyle = if (isDarkTheme) {
            SystemBarStyle.dark(Color.TRANSPARENT)
        } else {
            SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        }
        enableEdgeToEdge(
            statusBarStyle = barStyle,
            navigationBarStyle = barStyle,
        )
    }
}
