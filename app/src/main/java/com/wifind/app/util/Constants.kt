package com.wifind.app.util

object Constants {
    const val COLLECTION_SPOTS = "spots"
    const val COLLECTION_REPORTS = "reports"

    const val MAX_REPORTS = 1000L

    const val SPEED_TEST_BYTES = 1_000_000L

    const val RATING_WINDOW_DAYS = 30L

    const val CAMPUS_LAT = 13.7842948
    const val CAMPUS_LON = 121.07428
    const val CAMPUS_ZOOM = 18.0

    val CAMPUS_OUTLINE: List<Pair<Double, Double>> = listOf(
        13.7846551 to 121.073346,
        13.7841428 to 121.0734244,
        13.7840413 to 121.0734291,
        13.7840438 to 121.0738233,
        13.7834644 to 121.0738694,
        13.7830877 to 121.0745961,
        13.7837669 to 121.0752154,
        13.7844937 to 121.0751376,
        13.7844467 to 121.074311,
        13.7853386 to 121.0742454,
        13.7852788 to 121.073346,
        13.7846551 to 121.073346,
    )
}