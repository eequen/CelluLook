package com.wifind.app.ui.navigation

object Routes {
    const val HOME = "home"
    const val SPOTS = "spots"
    const val COMPARE = "compare"
    const val PROFILE = "profile"

    const val ALL_SPOTS = "spots/all"
    const val RATE = "rate"
    const val RATE_SUCCESS = "rate/success/{isNew}"
    const val SETTINGS = "settings" // Now inside Profile

    // Auth flow
    const val LANDING = "landing"
    const val NAME_FORM = "name_form"

    // Profile sub-screens
    const val HISTORY = "profile/history"
    const val SETTINGS_IN_PROFILE = "profile/settings"
    const val ABOUT = "profile/about"

    val TABS = setOf(HOME, SPOTS, COMPARE, PROFILE)

    val WITH_NAV_BAR = TABS + ALL_SPOTS

    fun rateSuccess(isNew: Boolean) = "rate/success/$isNew"
}