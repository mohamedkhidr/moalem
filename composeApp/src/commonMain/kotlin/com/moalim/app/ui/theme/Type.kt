package com.moalim.app.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import moalim.composeapp.generated.resources.Res
import moalim.composeapp.generated.resources.cairo_bold
import moalim.composeapp.generated.resources.cairo_semibold
import moalim.composeapp.generated.resources.ibm_plex_sans_arabic_medium
import moalim.composeapp.generated.resources.ibm_plex_sans_arabic_regular
import moalim.composeapp.generated.resources.ibm_plex_sans_arabic_semibold
import org.jetbrains.compose.resources.Font

@Composable
fun rememberMoallemTypography(): Typography {
    val cairoSemiBold = Font(Res.font.cairo_semibold, FontWeight.SemiBold)
    val cairoBold = Font(Res.font.cairo_bold, FontWeight.Bold)
    val ibmRegular = Font(Res.font.ibm_plex_sans_arabic_regular, FontWeight.Normal)
    val ibmMedium = Font(Res.font.ibm_plex_sans_arabic_medium, FontWeight.Medium)
    val ibmSemiBold = Font(Res.font.ibm_plex_sans_arabic_semibold, FontWeight.SemiBold)

    return remember(cairoSemiBold, cairoBold, ibmRegular, ibmMedium, ibmSemiBold) {
        val headlineFontFamily = FontFamily(cairoSemiBold, cairoBold)
        val bodyFontFamily = FontFamily(ibmRegular, ibmMedium, ibmSemiBold)

        Typography(
            displaySmall = TextStyle(
                fontFamily = headlineFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 32.sp,
                lineHeight = 40.sp,
            ),
            headlineLarge = TextStyle(
                fontFamily = headlineFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 28.sp,
                lineHeight = 36.sp,
            ),
            headlineMedium = TextStyle(
                fontFamily = headlineFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp,
                lineHeight = 32.sp,
            ),
            headlineSmall = TextStyle(
                fontFamily = headlineFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 20.sp,
                lineHeight = 28.sp,
            ),
            titleLarge = TextStyle(
                fontFamily = headlineFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                lineHeight = 26.sp,
            ),
            titleMedium = TextStyle(
                fontFamily = headlineFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 16.sp,
                lineHeight = 24.sp,
            ),
            titleSmall = TextStyle(
                fontFamily = bodyFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                lineHeight = 20.sp,
            ),
            bodyLarge = TextStyle(
                fontFamily = bodyFontFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 16.sp,
                lineHeight = 24.sp,
            ),
            bodyMedium = TextStyle(
                fontFamily = bodyFontFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 14.sp,
                lineHeight = 20.sp,
            ),
            bodySmall = TextStyle(
                fontFamily = bodyFontFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 12.sp,
                lineHeight = 16.sp,
            ),
            labelLarge = TextStyle(
                fontFamily = bodyFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                lineHeight = 20.sp,
            ),
            labelMedium = TextStyle(
                fontFamily = bodyFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 12.sp,
                lineHeight = 16.sp,
            ),
            labelSmall = TextStyle(
                fontFamily = bodyFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 11.sp,
                lineHeight = 16.sp,
            ),
        )
    }
}
