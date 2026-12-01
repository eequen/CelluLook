package com.wifind.app

import com.wifind.app.ui.components.ratingLabel
import com.wifind.app.ui.screens.spots.ResultsAction
import com.wifind.app.ui.screens.spots.resultsAction
import org.junit.Assert.assertEquals
import org.junit.Test

class RatingAndResultsTest {

    @Test
    fun wholeRatings_haveNoDecimal() {
        assertEquals("5/5", ratingLabel(5.0))
        assertEquals("3/5", ratingLabel(3.0))
        assertEquals("5/5", ratingLabel(4.96))
    }

    @Test
    fun otherRatings_keepOneDecimal() {
        assertEquals("4.5/5", ratingLabel(4.5))
        assertEquals("3.7/5", ratingLabel(3.6667))
    }

    @Test
    fun resultsAction_followsWifiThenCampusThenGuest() {
        assertEquals(ResultsAction.WIFI_BLOCKED, resultsAction(onWifi = true, outsideCampus = true, isGuest = true))
        assertEquals(ResultsAction.OUTSIDE_CAMPUS, resultsAction(onWifi = false, outsideCampus = true, isGuest = true))
        assertEquals(ResultsAction.SIGN_IN, resultsAction(onWifi = false, outsideCampus = false, isGuest = true))
        assertEquals(ResultsAction.ADD, resultsAction(onWifi = false, outsideCampus = false, isGuest = false))
    }
}
