@file:OptIn(ExperimentalTextApi::class)

package com.wifind.app.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.wifind.app.R

private fun inter(weight: FontWeight, axisValue: Int) = Font(
    resId = R.font.inter,
    weight = weight,
    variationSettings = FontVariation.Settings(FontVariation.weight(axisValue))
)

val WiFindFontFamily = FontFamily(
    inter(FontWeight.Normal, 400),
    inter(FontWeight.Medium, 500),
    inter(FontWeight.SemiBold, 600),
    inter(FontWeight.Bold, 700),
)

object WiFindType {
    val screenTitle = TextStyle(
        fontFamily = WiFindFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 18.sp,
        lineHeight = 24.sp,
    )

    val sectionHeading = TextStyle(
        fontFamily = WiFindFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 17.sp,
        lineHeight = 22.sp,
    )

    val cardTitle = TextStyle(
        fontFamily = WiFindFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 15.sp,
        lineHeight = 19.sp,
    )

    val cardSubtitle = TextStyle(
        fontFamily = WiFindFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 16.sp,
    )

    val rating = TextStyle(
        fontFamily = WiFindFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 15.sp,
        lineHeight = 19.sp,
    )

    val chipLabel = TextStyle(
        fontFamily = WiFindFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
    )

    val navLabel = TextStyle(
        fontFamily = WiFindFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 16.sp,
    )

    val buttonLabel = TextStyle(
        fontFamily = WiFindFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 15.sp,
        lineHeight = 20.sp,
    )

    // Aliases used by CelluLook screens
    val heading1 = screenTitle
    val body1 = TextStyle(
        fontFamily = WiFindFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp,
    )
    val body2 = TextStyle(
        fontFamily = WiFindFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 18.sp,
    )
    val caption = TextStyle(
        fontFamily = WiFindFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 11.sp,
        lineHeight = 14.sp,
    )
}

private fun TextStyle.inter() = copy(fontFamily = WiFindFontFamily)

private val defaults = Typography()

val WiFindTypography = Typography(
    displayLarge = defaults.displayLarge.inter(),
    displayMedium = defaults.displayMedium.inter(),
    displaySmall = defaults.displaySmall.inter(),
    headlineLarge = defaults.headlineLarge.inter(),
    headlineMedium = defaults.headlineMedium.inter(),
    headlineSmall = WiFindType.screenTitle,
    titleLarge = WiFindType.sectionHeading,
    titleMedium = WiFindType.cardTitle,
    titleSmall = defaults.titleSmall.inter(),
    bodyLarge = defaults.bodyLarge.inter(),
    bodyMedium = WiFindType.cardSubtitle,
    bodySmall = defaults.bodySmall.inter(),
    labelLarge = WiFindType.buttonLabel,
    labelMedium = WiFindType.chipLabel,
    labelSmall = WiFindType.navLabel,
)