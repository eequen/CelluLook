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

/**
 * Inter, bundled as a variable font in `res/font/inter.ttf` (UI_SPEC §3:
 * "Font: Inter"). One [Font] entry per weight so the `wght` axis is applied
 * explicitly on every API level we support (minSdk 26).
 */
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

/** Type scale from UI_SPEC §3 (approx.). */
object WiFindType {
    /** Screen title, 20 sp bold. */
    val screenTitle = TextStyle(
        fontFamily = WiFindFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        lineHeight = 26.sp,
    )

    /** Section heading ("Find a good spot", "Recommended Spots"), 17 sp bold. */
    val sectionHeading = TextStyle(
        fontFamily = WiFindFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 17.sp,
        lineHeight = 22.sp,
    )

    /** Card title, 16 sp bold. */
    val cardTitle = TextStyle(
        fontFamily = WiFindFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 16.sp,
        lineHeight = 20.sp,
    )

    /** Card subtitle, 12 sp regular. */
    val cardSubtitle = TextStyle(
        fontFamily = WiFindFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 16.sp,
    )

    /** Input text and one-line body copy (search field, info-card line), 14 sp regular. */
    val bodyText = TextStyle(
        fontFamily = WiFindFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 18.sp,
    )

    /** Rating ("4.5/5"), 16 sp bold. */
    val rating = TextStyle(
        fontFamily = WiFindFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 16.sp,
        lineHeight = 20.sp,
    )

    /** Filter-chip label, 13 sp. */
    val chipLabel = TextStyle(
        fontFamily = WiFindFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 13.sp,
        lineHeight = 16.sp,
    )

    /** Bottom-nav label, 11 sp. */
    val navLabel = TextStyle(
        fontFamily = WiFindFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 11.sp,
        lineHeight = 14.sp,
    )

    /** Button label, 17 sp bold. */
    val buttonLabel = TextStyle(
        fontFamily = WiFindFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 17.sp,
        lineHeight = 22.sp,
    )
}

private fun TextStyle.inter() = copy(fontFamily = WiFindFontFamily)

private val defaults = Typography()

/**
 * MaterialTheme typography: every slot uses Inter, and the slots the app
 * actually draws text with carry the exact scale from UI_SPEC §3.
 */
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
