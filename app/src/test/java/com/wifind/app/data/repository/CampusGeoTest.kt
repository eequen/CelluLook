package com.wifind.app.data.repository

import com.wifind.app.util.CampusGeo
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CampusGeoTest {

    @Test
    fun campusCenter_isInside() {
        assertTrue(CampusGeo.contains(13.7842948, 121.07428))
    }

    @Test
    fun farAwayDorm_isOutside() {
        // Lipa City, about 15 km away
        assertFalse(CampusGeo.contains(13.9411, 121.1631))
    }

    @Test
    fun justOutsideTheNorthEdge_isOutside() {
        assertFalse(CampusGeo.contains(13.7860, 121.0740))
    }
}
