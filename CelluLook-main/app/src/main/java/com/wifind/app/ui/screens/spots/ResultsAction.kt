package com.wifind.app.ui.screens.spots

/** What the connection test results offer below the numbers. */
enum class ResultsAction { WIFI_BLOCKED, OUTSIDE_CAMPUS, SIGN_IN, ADD }

/** Wi-Fi and off-campus come first: signing in would not unblock either one. */
fun resultsAction(onWifi: Boolean, outsideCampus: Boolean, isGuest: Boolean): ResultsAction = when {
    onWifi -> ResultsAction.WIFI_BLOCKED
    outsideCampus -> ResultsAction.OUTSIDE_CAMPUS
    isGuest -> ResultsAction.SIGN_IN
    else -> ResultsAction.ADD
}
