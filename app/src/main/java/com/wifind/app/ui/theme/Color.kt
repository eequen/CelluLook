package com.wifind.app.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * Color tokens. Values sampled directly from the design PDF (AGENTS_REDESIGN
 * §3: "sample exact values from the PDF") — screens never hard-code a hex.
 */
object WiFindPalette {
    /** Primary text and icons (sampled #1B2538). */
    val ink = Color(0xFF1B2538)

    /** Primary buttons' gradient top, logo tile, divider line above the nav bar. */
    val navy = Color(0xFF0B3A74)

    /** Bottom of the navy vertical gradient (sampled #113560). */
    val navyDark = Color(0xFF113560)

    /** Screen background. */
    val surface = Color(0xFFFFFFFF)

    /** Spot cards, dropdown, search field, table, info cards (sampled #EEEEEE). */
    val card = Color(0xFFEEEEEE)

    /** Card outlines (1 dp). */
    val cardBorder = Color(0xFF8A8A8A)

    /** "Your Connection" / results / spot-detail panel (sampled #B5C4D5). */
    val connectionCard = Color(0xFFB5C4D5)

    /** Selected filter chip, selected radio card. */
    val selectedFill = Color(0xFF94A9C6)

    /** Pill behind the selected nav item (sampled #CED6E0). */
    val navSelected = Color(0xFFCED6E0)

    /** Rating text and green map pins, 4.0 and above (sampled #18B20F). */
    val ratingGood = Color(0xFF18B20F)

    /** Rating text and orange map pins, 3.0 to 3.9 (sampled #FF7B31). */
    val ratingFair = Color(0xFFFF7B31)

    /** Red map pins below 3.0 (sampled #B00000, AGENTS_REDESIGN §3). */
    val pinBad = Color(0xFFB00000)

    /** Inner card inside the Spots detail panel (sampled #C5CED7, mockup page 4). */
    val panelCard = Color(0xFFC5CED7)

    /** Border of that inner card and the map dropdown's row hairlines (sampled #8E9AA7). */
    val panelCardBorder = Color(0xFF8E9AA7)

    /** Map filter pill, dropdown rows, and zoom controls (sampled #B6C5D6). */
    val pill = Color(0xFFB6C5D6)

    /** Text/icons drawn on navy. */
    val onNavy = Color(0xFFFFFFFF)
}
