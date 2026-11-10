package com.wifind.app.ui.navigation

/** Route table for WiFind (UI_SPEC §6: four tabs + a nested reports flow). */
object Routes {
    // Top-level tabs — one destination each, state kept per tab.
    const val HOME = "home"
    const val SPOTS = "spots"
    const val COMPARE = "compare"
    const val REPORTS = "reports"

    // Pushed on top of the shell.
    const val SETTINGS = "settings"
    const val SPOT_DETAIL = "spot/{spotId}"
    const val REPORT = "report/{spotId}"
    const val COMPARE_SPOT = "compare/{spotId}"

    /** Routes that show the AppHeader and BottomNavBar. */
    val TABS = setOf(HOME, SPOTS, COMPARE, REPORTS)

    fun detail(spotId: String) = "spot/$spotId"
    fun report(spotId: String) = "report/$spotId"
    fun compare(spotId: String) = "compare/$spotId"
}
