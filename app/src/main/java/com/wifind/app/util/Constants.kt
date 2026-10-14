package com.wifind.app.util

/** Firestore collection names + misc constants. */
object Constants {
    const val COLLECTION_SPOTS = "spots"
    const val COLLECTION_REPORTS = "reports"
    /** Small download keeps data consumption low (Spec §5). */
    const val SPEED_TEST_BYTES = 1_000_000L
}
