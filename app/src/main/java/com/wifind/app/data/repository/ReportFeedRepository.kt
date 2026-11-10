package com.wifind.app.data.repository

import com.wifind.app.data.model.ConnectivityReport
import kotlinx.coroutines.flow.Flow

/**
 * Read side for the connectivity reports shown on Compare (UI_SPEC §5.3).
 * Screens depend on this interface only; the fake implementation feeds
 * build-order step 4, and step 7 swaps in the Firestore-backed one
 * (AGENTS.md architecture: reports live in Firestore).
 */
interface ReportFeedRepository {
    /**
     * Emits the reports recorded for [spotId]; empty when the spot has no
     * reports yet.
     */
    fun observeReports(spotId: String): Flow<List<ConnectivityReport>>
}
