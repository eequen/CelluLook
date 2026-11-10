package com.wifind.app.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * Color tokens from UI_SPEC §3. Every color in the app comes from here —
 * screens never hard-code a hex value.
 */
object WiFindPalette {
    /** Primary text and icons. */
    val ink = Color(0xFF1B2540)

    /** Primary buttons, logo tile, divider line above the nav bar. */
    val navy = Color(0xFF0B3D82)

    /** Bottom of the navy vertical gradient. */
    val navyDark = Color(0xFF12305F)

    /** Screen background. */
    val surface = Color(0xFFFFFFFF)

    /** Spot cards, dropdown, search field, table, info cards. */
    val card = Color(0xFFEDEDED)

    /** Card outlines (1 dp). */
    val cardBorder = Color(0xFF8A8A8A)

    /** "Your Connection" card. */
    val connectionCard = Color(0xFFBBC9DA)

    /** Selected filter chip, selected radio card. */
    val selectedFill = Color(0xFF94A9C6)

    /** Pill behind the selected nav item. */
    val navSelected = Color(0xFFCBD5E1)

    /** Rating text for 4.0 and above. */
    val ratingGood = Color(0xFF1EB01E)

    /** Rating text below 4.0. */
    val ratingFair = Color(0xFFFF7A35)

    /** Text/icons drawn on navy. */
    val onNavy = Color(0xFFFFFFFF)
}
