package com.wifind.app.ui.navigation

object Routes {
    const val SPOTS = "spots"
    const val SPOT_DETAIL = "spot/{spotId}"
    const val REPORT = "report/{spotId}"
    const val COMPARE = "compare/{spotId}"

    fun detail(spotId: String) = "spot/$spotId"
    fun report(spotId: String) = "report/$spotId"
    fun compare(spotId: String) = "compare/$spotId"
}
