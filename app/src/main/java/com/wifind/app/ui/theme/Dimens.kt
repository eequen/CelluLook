package com.wifind.app.ui.theme

import androidx.compose.ui.unit.dp

/** Spacing and size tokens from UI_SPEC §3 (approx. values from the mockups). */
object WiFindDimens {
    /** Horizontal screen padding. */
    val screenHPadding = 20.dp

    /** Corner radius of cards. */
    val cardRadius = 14.dp

    /** Corner radius of buttons. */
    val buttonRadius = 12.dp

    /** Height of a spot card. */
    val spotCardHeight = 65.dp

    /** Vertical spacing between spot cards. */
    val spotCardSpacing = 16.dp

    /** Height of a primary button. */
    val buttonHeight = 40.dp

    /** Horizontal inset of the primary button from the screen edges. */
    val buttonHInset = 36.dp

    /** Logo tile in the AppHeader. */
    val headerLogoSize = 44.dp

    /** Pill behind the selected bottom-nav item. */
    val navPillRadius = 16.dp

    /** Divider / border hairline. */
    val hairline = 1.dp

    /** Height of the search field. */
    val searchFieldHeight = 48.dp

    /** Inner padding shared by cards (spot card, dropdown, info card, radio card). */
    val cardPadding = 16.dp

    /** Leading icon inside a spot card / info card / dropdown. */
    val spotIconSize = 28.dp

    /** Large icon inside a radio card. */
    val radioIconSize = 40.dp

    /** Horizontal / vertical padding inside a filter chip. */
    val chipHPadding = 14.dp
    val chipVPadding = 8.dp

    /** Gap between filter chips. */
    val chipSpacing = 8.dp

    /** Inner padding of the Home "YOUR CONNECTION" card. */
    val connectionCardPadding = 20.dp

    /** Wi-Fi icon inside the connection card. */
    val connectionIconSize = 40.dp

    /** Soft, low elevation on cards and buttons (UI_SPEC §3). */
    val cardShadow = 2.dp

    /** Row height in the Compare table (UI_SPEC §5.3, approx.). */
    val tableRowHeight = 48.dp

    /** Leading icon on a rate row (UI_SPEC §5.6, approx.). */
    val rateIconSize = 24.dp

    /** Filled/hollow star glyph in a rate row (mockup page 7, approx.). */
    val starIconSize = 22.dp

    /** Tappable box around each star, keeps the row's hit targets sane. */
    val starHitSize = 32.dp

    /** Minimum height of the "Additional details" field (mockup page 7). */
    val detailsFieldMinHeight = 64.dp

    /** Success icon on the confirmation screen (UI_SPEC §9.5). */
    val confirmIconSize = 56.dp

    // --- Spots map panel (mockup pages 4-6, AGENTS_REDESIGN §4.7) ---

    /** Inset of the inner card inside the detail panel (mockup page 4). */
    val panelInset = 12.dp

    /** Corner radius of the inner card inside the detail panel (mockup page 4). */
    val panelCardRadius = 12.dp

    /** Height of the dark gradient along the map's bottom edge (mockup pages 3-6). */
    val mapGradientHeight = 56.dp

    /** Locate / zoom buttons over the map (mockup pages 4-6). */
    val mapControlSize = 28.dp

    /** Closed width of the map's filter pill (mockup page 4). */
    val mapPillMinWidth = 102.dp
}
