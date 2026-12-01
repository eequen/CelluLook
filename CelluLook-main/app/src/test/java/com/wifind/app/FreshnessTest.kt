package com.wifind.app.util

import org.junit.Assert.assertEquals
import org.junit.Test

class FreshnessTest {
    @Test
    fun label_minutesHoursDays() {
        val now = 1_000_000_000L
        assertEquals("just now", Freshness.label(now - 10_000, now))
        assertEquals("5 min ago", Freshness.label(now - 5 * 60_000, now))
        assertEquals("3 h ago", Freshness.label(now - 3 * 3_600_000, now))
        assertEquals("2 d ago", Freshness.label(now - 2 * 86_400_000, now))
    }
}
