package com.moalim.app

import androidx.compose.ui.graphics.Color
import com.moalim.app.navigation.TopLevelDestination
import com.moalim.app.ui.theme.MoallemPalette
import kotlin.test.Test
import kotlin.test.assertEquals

class ComposeAppCommonTest {

    @Test
    fun desktopTopNavigationExposesExactFiveArabicTabs() {
        assertEquals(
            listOf(
                "الجدول والحصص",
                "المجموعات",
                "الطلاب",
                "المالية",
                "الإحصائيات",
            ),
            TopLevelDestination.desktopTabs.map { it.desktopLabel },
        )
    }

    @Test
    fun mobileBottomNavigationExposesExactFourArabicTabs() {
        assertEquals(
            listOf(
                "الرئيسية",
                "المجموعات",
                "الطلاب",
                "المالية",
            ),
            TopLevelDestination.mobileTabs.map { it.mobileLabel },
        )
    }

    @Test
    fun designSystemTokensMatchMoallemPalette() {
        assertEquals(Color(0xFF0B1120), MoallemPalette.DarkBackground)
        assertEquals(Color(0xFF111827), MoallemPalette.DarkSurfaceContainerLowest)
        assertEquals(Color(0xFF1E293B), MoallemPalette.DarkSurfaceContainerLow)
        assertEquals(Color(0xFF60A5FA), MoallemPalette.DarkPrimary)
        assertEquals(Color(0xFF0B1120), MoallemPalette.DarkOnPrimary)
        assertEquals(Color(0xFFF8FAFC), MoallemPalette.DarkOnSurface)
        assertEquals(Color(0xFFCBD5E1), MoallemPalette.DarkOnSurfaceVariant)
        assertEquals(Color(0xFF94A3B8), MoallemPalette.DarkOutline)

        assertEquals(Color(0xFFF7F8FA), MoallemPalette.LightBackground)
        assertEquals(Color(0xFF0037B0), MoallemPalette.LightPrimary)
        assertEquals(Color(0xFFEFF4FF), MoallemPalette.LightPrimaryContainer)
        assertEquals(Color(0xFF1E3A8A), MoallemPalette.DarkPrimaryContainer)
        assertEquals(Color(0xFF0F172A), MoallemPalette.LightOnSurface)
        assertEquals(Color(0xFF475569), MoallemPalette.LightOnSurfaceVariant)

        assertEquals(Color(0xFF2563EB), MoallemPalette.GradeOne)
        assertEquals(Color(0xFF16A34A), MoallemPalette.GradeTwo)
        assertEquals(Color(0xFFEA580C), MoallemPalette.GradeThree)
    }
}
