package com.wifind.app.util

import com.wifind.app.data.model.Spot
import org.junit.Assert.assertEquals
import org.junit.Test

class SpotTest {

    @Test
    fun detailLine_joinsBuildingAndFloor() {
        assertEquals("AEB Floor 2", Spot(building = "AEB", floor = "Floor 2").detailLine())
    }

    @Test
    fun detailLine_buildingOnly() {
        assertEquals("In front of CICS", Spot(building = "In front of CICS", floor = "").detailLine())
    }

    @Test
    fun detailLine_blankWhenTeamHasNotSuppliedIt() {
        // UI_SPEC §8: RGR / Albert Einstein detail lines are TBD, never joke text.
        assertEquals("", Spot(building = "", floor = " ").detailLine())
    }
}
