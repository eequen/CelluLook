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

    /** Section heading ("Find a good spot", "YOUR CONNECTION"), 20 sp bold (PDF sample). */
    val sectionHeading = TextStyle(
        fontFamily = WiFindFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        lineHeight = 26.sp,
    )

    /** Card title ("Library"), 17.5 sp bold (PDF sample). */
    val cardTitle = TextStyle(
        fontFamily = WiFindFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 17.5.sp,
        lineHeight = 22.sp,
    )

    /** Card subtitle, 12.5 sp regular (PDF sample). */
    val cardSubtitle = TextStyle(
        fontFamily = WiFindFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 12.5.sp,
        lineHeight = 16.sp,
    )

    /** Input text and one-line body copy (search field, info-card line), 14 sp regular. */
    val bodyText = TextStyle(
        fontFamily = WiFindFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 18.sp,
    )

    /** Rating ("4.5/5"), 17.5 sp bold (PDF sample). */
    val rating = TextStyle(
        fontFamily = WiFindFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 17.5.sp,
        lineHeight = 22.sp,
    )

    /** Filter-chip label, 13 sp. */
    val chipLabel = TextStyle(
        fontFamily = WiFindFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 13.sp,
        lineHeight = 16.sp,
    )

    /** Bottom-nav label, 12.5 sp (PDF sample). */
    val navLabel = TextStyle(
        fontFamily = WiFindFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 12.5.sp,
        lineHeight = 16.sp,
    )

    /** Button label, 20 sp bold (PDF sample). */
    val buttonLabel = TextStyle(
        fontFamily = WiFindFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        lineHeight = 26.sp,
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
