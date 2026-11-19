package com.wifind.app.ui.navigation

/** Route table for WiFind (UI_SPEC §6: four tabs + a nested reports flow). */
object Routes {
    // Top-level tabs — one destination each, state kept per tab.
    const val HOME = "home"
    const val SPOTS = "spots"
    const val COMPARE = "compare"
    const val REPORTS = "reports"

    // Reports flow (UI_SPEC §6): nested graph, back arrow returns one step.
    // `REPORTS` is the tab holding the type step and pushes into the graph,
    // which starts at the location step (AGENTS_REDESIGN §4.7: the Spots
    // "Add Location" button enters the flow there). The location step keeps
    // the shell (AppHeader + BottomNavBar) per the mockups, the rate and
    // confirmation steps are full-screen.
    const val REPORTS_FLOW = "reports_flow"
    const val REPORTS_LOCATION = "reports/location"
    const val REPORTS_RATE = "reports/rate"
    const val REPORTS_CONFIRM = "reports/confirm"

    // Pushed on top of the shell.
    const val SETTINGS = "settings"
    const val SPOT_DETAIL = "spot/{spotId}"
    const val COMPARE_SPOT = "compare/{spotId}"

    /** Routes that show the AppHeader and BottomNavBar. */
    val TABS = setOf(HOME, SPOTS, COMPARE, REPORTS)

    /** Shell routes: the tabs plus the reports flow's location step. */
    val SHELL = TABS + REPORTS_LOCATION

    fun detail(spotId: String) = "spot/$spotId"
    fun compare(spotId: String) = "compare/$spotId"

    /** Tab a shell route belongs to, for the nav bar's selected pill. */
    fun tabOf(route: String?): String? = when (route) {
        REPORTS_LOCATION -> REPORTS
        else -> route
    }
}
