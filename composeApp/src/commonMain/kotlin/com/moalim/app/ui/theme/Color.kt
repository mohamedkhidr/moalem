package com.moalim.app.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

object MoallemPalette {
    // Dark tokens (default)
    val DarkBackground = Color(0xFF0B1120)
    val DarkSurfaceContainerLowest = Color(0xFF111827)
    val DarkSurfaceContainerLow = Color(0xFF1E293B)
    val DarkPrimary = Color(0xFF60A5FA)
    val DarkOnPrimary = Color(0xFF0B1120)
    val DarkOnSurface = Color(0xFFF8FAFC)
    val DarkOnSurfaceVariant = Color(0xFFCBD5E1)
    val DarkOutline = Color(0xFF94A3B8)
    val DarkOutlineVariant = Color(0xFF334155)
    val DarkLivePillContainer = Color(0xFF064E3B)
    val DarkLivePillContent = Color(0xFF6EE7B7)

    // Light tokens (toggleable via moallem_theme = "light")
    val LightBackground = Color(0xFFF6F8FB)
    val LightSurfaceContainerLowest = Color(0xFFFFFFFF)
    val LightSurfaceContainerLow = Color(0xFFF1F5F9)
    val LightPrimary = Color(0xFF2563EB)
    val LightOnPrimary = Color(0xFFFFFFFF)
    val LightOnSurface = Color(0xFF0F172A)
    val LightOnSurfaceVariant = Color(0xFF475569)
    val LightOutline = Color(0xFFCBD5E1)
    val LightOutlineVariant = Color(0xFFE2E8F0)
    val LightLivePillContainer = Color(0xFFDCFCE7)
    val LightLivePillContent = Color(0xFF166534)

    // Secondary grade accents (shared across both themes)
    val GradeOne = Color(0xFF2563EB)   // الأول الثانوي
    val GradeTwo = Color(0xFF16A34A)   // الثاني الثانوي
    val GradeThree = Color(0xFFEA580C) // الثالث الثانوي
}

@Immutable
data class MoallemExtendedColors(
    val surfaceContainerLowest: Color,
    val surfaceContainerLow: Color,
    val gradeOne: Color = MoallemPalette.GradeOne,
    val gradeTwo: Color = MoallemPalette.GradeTwo,
    val gradeThree: Color = MoallemPalette.GradeThree,
    val livePillContainer: Color,
    val livePillContent: Color,
    val isDark: Boolean,
)

val DarkMoallemExtendedColors = MoallemExtendedColors(
    surfaceContainerLowest = MoallemPalette.DarkSurfaceContainerLowest,
    surfaceContainerLow = MoallemPalette.DarkSurfaceContainerLow,
    livePillContainer = MoallemPalette.DarkLivePillContainer,
    livePillContent = MoallemPalette.DarkLivePillContent,
    isDark = true,
)

val LightMoallemExtendedColors = MoallemExtendedColors(
    surfaceContainerLowest = MoallemPalette.LightSurfaceContainerLowest,
    surfaceContainerLow = MoallemPalette.LightSurfaceContainerLow,
    livePillContainer = MoallemPalette.LightLivePillContainer,
    livePillContent = MoallemPalette.LightLivePillContent,
    isDark = false,
)
