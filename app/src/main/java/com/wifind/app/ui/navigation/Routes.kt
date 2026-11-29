package com.wifind.app.ui.navigation

object Routes {
    const val HOME = "home"
    const val SPOTS = "spots"
    const val COMPARE = "compare"

    const val ALL_SPOTS = "spots/all"
    const val RATE = "rate"
    const val RATE_SUCCESS = "rate/success/{isNew}"
    const val SETTINGS = "settings"

    val TABS = setOf(HOME, SPOTS, COMPARE)

    val WITH_NAV_BAR = TABS + ALL_SPOTS

    fun rateSuccess(isNew: Boolean) = "rate/success/$isNew"
}