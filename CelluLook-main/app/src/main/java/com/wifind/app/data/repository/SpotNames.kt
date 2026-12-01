package com.wifind.app.data.repository

import com.wifind.app.data.model.Area
import com.wifind.app.data.model.Spot

object SpotNames {

    fun closeMatch(typed: String, spots: List<Spot>): Spot? {
        val key = Spot.keyOf(typed)
        if (key.length < 4 || spots.any { it.nameKey == key }) return null
        return spots
            .map { it to distance(key, it.nameKey) }
            .filter { (spot, d) -> d in 1..maxTypos(spot.nameKey) }
            .minByOrNull { it.second }
            ?.first
    }

    /** An existing area with a very similar name, for "Did you mean...?". */
    fun closeArea(typed: String, areas: List<Area>): Area? {
        val key = Area.keyOf(typed)
        if (key.length < 4 || areas.any { it.nameKey == key }) return null
        return areas
            .map { it to distance(key, it.nameKey) }
            .filter { (area, d) -> d in 1..maxTypos(area.nameKey) }
            .minByOrNull { it.second }
            ?.first
    }

    private fun maxTypos(name: String): Int = if (name.length <= 6) 1 else 2

    fun distance(a: String, b: String): Int {
        var prev = IntArray(b.length + 1) { it }
        for (i in 1..a.length) {
            val cur = IntArray(b.length + 1)
            cur[0] = i
            for (j in 1..b.length) {
                val cost = if (a[i - 1] == b[j - 1]) 0 else 1
                cur[j] = minOf(prev[j] + 1, cur[j - 1] + 1, prev[j - 1] + cost)
            }
            prev = cur
        }
        return prev[b.length]
    }
}