package com.moalim.app.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/**
 * Color palette synced 1:1 with Stitch project:
 * "Arabic Tutoring Management Dashboard" (projects/5846856181462907705)
 * Design System: مُعلّم — Design System (assets/canvas_node_node_8398359104857818021)
 */
object MoallemPalette {
    // Dark tokens (default)
    val DarkBackground = Color(0xFF0B1120)
    val DarkOnBackground = Color(0xFFF1F5F9)
    val DarkSurfaceContainerLowest = Color(0xFF111827)
    val DarkSurfaceContainerLow = Color(0xFF1E293B)
    val DarkSurfaceContainer = Color(0xFF334155)
    val DarkSurfaceContainerHigh = Color(0xFF475569)
    val DarkPrimary = Color(0xFF60A5FA)
    val DarkOnPrimary = Color(0xFF0B1120)
    val DarkPrimaryContainer = Color(0xFF1E3A8A)
    val DarkOnPrimaryContainer = Color(0xFFDBEAFE)
    val DarkSecondary = Color(0xFFCBD5E1)
    val DarkOnSecondary = Color(0xFF0F172A)
    val DarkOnSurface = Color(0xFFF8FAFC)
    val DarkOnSurfaceVariant = Color(0xFFCBD5E1)
    val DarkOutline = Color(0xFF94A3B8)
    val DarkOutlineVariant = Color(0xFF334155)
    val DarkError = Color(0xFFF87171)
    val DarkOnError = Color(0xFF450A0A)
    val DarkErrorContainer = Color(0xFF7F1D1D)
    val DarkOnErrorContainer = Color(0xFFFEE2E2)

    // Light tokens (toggleable via moallem_theme = "light")
    val LightBackground = Color(0xFFF7F8FA)
    val LightOnBackground = Color(0xFF0F172A)
    val LightSurfaceContainerLowest = Color(0xFFFFFFFF)
    val LightSurfaceContainerLow = Color(0xFFF1F5F9)
    val LightSurfaceContainer = Color(0xFFE2E8F0)
    val LightSurfaceContainerHigh = Color(0xFFCBD5E1)
    val LightPrimary = Color(0xFF0037B0)
    val LightOnPrimary = Color(0xFFFFFFFF)
    val LightPrimaryContainer = Color(0xFFEFF4FF)
    val LightOnPrimaryContainer = Color(0xFF1E3A8A)
    val LightSecondary = Color(0xFF475569)
    val LightOnSecondary = Color(0xFFFFFFFF)
    val LightOnSurface = Color(0xFF0F172A)
    val LightOnSurfaceVariant = Color(0xFF475569)
    val LightOutline = Color(0xFF64748B)
    val LightOutlineVariant = Color(0xFFE2E8F0)
    val LightError = Color(0xFFDC2626)
    val LightOnError = Color(0xFFFFFFFF)
    val LightErrorContainer = Color(0xFFFEF2F2)
    val LightOnErrorContainer = Color(0xFF991B1B)

    // Grade accents (shared)
    val GradeOne = Color(0xFF2563EB)   // أولى ثانوي
    val GradeTwo = Color(0xFF16A34A)   // ثانية ثانوي
    val GradeThree = Color(0xFFEA580C) // ثالثة ثانوي

    // Grade containers (Light from Stitch + WCAG AA Dark pairs)
    val LightGradeOneContainer = Color(0xFFEFF6FF)
    val LightOnGradeOneContainer = Color(0xFF1E40AF)
    val DarkGradeOneContainer = Color(0xFF172554)
    val DarkOnGradeOneContainer = Color(0xFF93C5FD)

    val LightGradeTwoContainer = Color(0xFFF0FDF4)
    val LightOnGradeTwoContainer = Color(0xFF166534)
    val DarkGradeTwoContainer = Color(0xFF052E16)
    val DarkOnGradeTwoContainer = Color(0xFF86EFAC)

    val LightGradeThreeContainer = Color(0xFFFFF7ED)
    val LightOnGradeThreeContainer = Color(0xFF9A3412)
    val DarkGradeThreeContainer = Color(0xFF431407)
    val DarkOnGradeThreeContainer = Color(0xFFFDBA74)

    // Semantic Success & Warning (Stitch)
    val Success = Color(0xFF15803D)
    val LightSuccessContainer = Color(0xFFDCFCE7)
    val LightOnSuccessContainer = Color(0xFF14532D)
    val DarkSuccessContainer = Color(0xFF064E3B)
    val DarkOnSuccessContainer = Color(0xFF6EE7B7)

    val Warning = Color(0xFFB45309)
    val LightWarningContainer = Color(0xFFFEF3C7)
    val LightOnWarningContainer = Color(0xFF78350F)
    val DarkWarningContainer = Color(0xFF451A03)
    val DarkOnWarningContainer = Color(0xFFFCD34D)
}

@Immutable
data class MoallemExtendedColors(
    val surfaceContainerLowest: Color,
    val surfaceContainerLow: Color,
    val surfaceContainer: Color,
    val surfaceContainerHigh: Color,
    val gradeOne: Color = MoallemPalette.GradeOne,
    val gradeOneContainer: Color,
    val onGradeOneContainer: Color,
    val gradeTwo: Color = MoallemPalette.GradeTwo,
    val gradeTwoContainer: Color,
    val onGradeTwoContainer: Color,
    val gradeThree: Color = MoallemPalette.GradeThree,
    val gradeThreeContainer: Color,
    val onGradeThreeContainer: Color,
    val success: Color = MoallemPalette.Success,
    val successContainer: Color,
    val onSuccessContainer: Color,
    val warning: Color = MoallemPalette.Warning,
    val warningContainer: Color,
    val onWarningContainer: Color,
    val livePillContainer: Color,
    val livePillContent: Color,
    val isDark: Boolean,
)

val DarkMoallemExtendedColors = MoallemExtendedColors(
    surfaceContainerLowest = MoallemPalette.DarkSurfaceContainerLowest,
    surfaceContainerLow = MoallemPalette.DarkSurfaceContainerLow,
    surfaceContainer = MoallemPalette.DarkSurfaceContainer,
    surfaceContainerHigh = MoallemPalette.DarkSurfaceContainerHigh,
    gradeOneContainer = MoallemPalette.DarkGradeOneContainer,
    onGradeOneContainer = MoallemPalette.DarkOnGradeOneContainer,
    gradeTwoContainer = MoallemPalette.DarkGradeTwoContainer,
    onGradeTwoContainer = MoallemPalette.DarkOnGradeTwoContainer,
    gradeThreeContainer = MoallemPalette.DarkGradeThreeContainer,
    onGradeThreeContainer = MoallemPalette.DarkOnGradeThreeContainer,
    successContainer = MoallemPalette.DarkSuccessContainer,
    onSuccessContainer = MoallemPalette.DarkOnSuccessContainer,
    warningContainer = MoallemPalette.DarkWarningContainer,
    onWarningContainer = MoallemPalette.DarkOnWarningContainer,
    livePillContainer = MoallemPalette.DarkSuccessContainer,
    livePillContent = MoallemPalette.DarkOnSuccessContainer,
    isDark = true,
)

val LightMoallemExtendedColors = MoallemExtendedColors(
    surfaceContainerLowest = MoallemPalette.LightSurfaceContainerLowest,
    surfaceContainerLow = MoallemPalette.LightSurfaceContainerLow,
    surfaceContainer = MoallemPalette.LightSurfaceContainer,
    surfaceContainerHigh = MoallemPalette.LightSurfaceContainerHigh,
    gradeOneContainer = MoallemPalette.LightGradeOneContainer,
    onGradeOneContainer = MoallemPalette.LightOnGradeOneContainer,
    gradeTwoContainer = MoallemPalette.LightGradeTwoContainer,
    onGradeTwoContainer = MoallemPalette.LightOnGradeTwoContainer,
    gradeThreeContainer = MoallemPalette.LightGradeThreeContainer,
    onGradeThreeContainer = MoallemPalette.LightOnGradeThreeContainer,
    successContainer = MoallemPalette.LightSuccessContainer,
    onSuccessContainer = MoallemPalette.LightOnSuccessContainer,
    warningContainer = MoallemPalette.LightWarningContainer,
    onWarningContainer = MoallemPalette.LightOnWarningContainer,
    livePillContainer = MoallemPalette.LightSuccessContainer,
    livePillContent = MoallemPalette.LightOnSuccessContainer,
    isDark = false,
)
