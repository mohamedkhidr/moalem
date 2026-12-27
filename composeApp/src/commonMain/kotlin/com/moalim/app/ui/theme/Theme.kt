package com.moalim.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection

private val MoallemDarkColorScheme = darkColorScheme(
    primary = MoallemPalette.DarkPrimary,
    onPrimary = MoallemPalette.DarkOnPrimary,
    primaryContainer = MoallemPalette.DarkPrimaryContainer,
    onPrimaryContainer = MoallemPalette.DarkOnPrimaryContainer,
    secondary = MoallemPalette.DarkSecondary,
    onSecondary = MoallemPalette.DarkOnSecondary,
    secondaryContainer = MoallemPalette.DarkSurfaceContainerLow,
    onSecondaryContainer = MoallemPalette.DarkOnSurface,
    background = MoallemPalette.DarkBackground,
    onBackground = MoallemPalette.DarkOnBackground,
    surface = MoallemPalette.DarkSurfaceContainerLowest,
    onSurface = MoallemPalette.DarkOnSurface,
    surfaceVariant = MoallemPalette.DarkSurfaceContainerLow,
    onSurfaceVariant = MoallemPalette.DarkOnSurfaceVariant,
    surfaceContainerLowest = MoallemPalette.DarkSurfaceContainerLowest,
    surfaceContainerLow = MoallemPalette.DarkSurfaceContainerLow,
    surfaceContainer = MoallemPalette.DarkSurfaceContainer,
    surfaceContainerHigh = MoallemPalette.DarkSurfaceContainerHigh,
    outline = MoallemPalette.DarkOutline,
    outlineVariant = MoallemPalette.DarkOutlineVariant,
    error = MoallemPalette.DarkError,
    onError = MoallemPalette.DarkOnError,
    errorContainer = MoallemPalette.DarkErrorContainer,
    onErrorContainer = MoallemPalette.DarkOnErrorContainer,
)

private val MoallemLightColorScheme = lightColorScheme(
    primary = MoallemPalette.LightPrimary,
    onPrimary = MoallemPalette.LightOnPrimary,
    primaryContainer = MoallemPalette.LightPrimaryContainer,
    onPrimaryContainer = MoallemPalette.LightOnPrimaryContainer,
    secondary = MoallemPalette.LightSecondary,
    onSecondary = MoallemPalette.LightOnSecondary,
    secondaryContainer = MoallemPalette.LightSurfaceContainerLow,
    onSecondaryContainer = MoallemPalette.LightOnSurface,
    background = MoallemPalette.LightBackground,
    onBackground = MoallemPalette.LightOnBackground,
    surface = MoallemPalette.LightSurfaceContainerLowest,
    onSurface = MoallemPalette.LightOnSurface,
    surfaceVariant = MoallemPalette.LightSurfaceContainerLow,
    onSurfaceVariant = MoallemPalette.LightOnSurfaceVariant,
    surfaceContainerLowest = MoallemPalette.LightSurfaceContainerLowest,
    surfaceContainerLow = MoallemPalette.LightSurfaceContainerLow,
    surfaceContainer = MoallemPalette.LightSurfaceContainer,
    surfaceContainerHigh = MoallemPalette.LightSurfaceContainerHigh,
    outline = MoallemPalette.LightOutline,
    outlineVariant = MoallemPalette.LightOutlineVariant,
    error = MoallemPalette.LightError,
    onError = MoallemPalette.LightOnError,
    errorContainer = MoallemPalette.LightErrorContainer,
    onErrorContainer = MoallemPalette.LightOnErrorContainer,
)

val LocalMoallemColors = staticCompositionLocalOf { DarkMoallemExtendedColors }

object MoallemTheme {
    val colors: MoallemExtendedColors
        @Composable
        @ReadOnlyComposable
        get() = LocalMoallemColors.current
}

@Composable
fun MoallemTheme(
    darkTheme: Boolean = true,
    layoutDirection: LayoutDirection = LayoutDirection.Rtl,
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) MoallemDarkColorScheme else MoallemLightColorScheme
    val extendedColors = if (darkTheme) DarkMoallemExtendedColors else LightMoallemExtendedColors
    val typography = rememberMoallemTypography()

    CompositionLocalProvider(
        LocalLayoutDirection provides layoutDirection,
        LocalMoallemColors provides extendedColors,
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            content = content,
        )
    }
}
