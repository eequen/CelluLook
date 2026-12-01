package com.wifind.app.util

/** Freshness indicator: every result shows its age (Spec §5). */
object Freshness {
    fun label(epochMs: Long, nowMs: Long = System.currentTimeMillis()): String {
        if (epochMs <= 0) return "never tested"
        val mins = (nowMs - epochMs).coerceAtLeast(0) / 60_000
        return when {
            mins < 1 -> "just now"
            mins < 60 -> "$mins min ago"
            mins < 60 * 24 -> "${mins / 60} h ago"
            else -> "${mins / (60 * 24)} d ago"
        }
    }
}
