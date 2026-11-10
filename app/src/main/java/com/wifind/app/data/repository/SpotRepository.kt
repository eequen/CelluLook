package com.wifind.app.data.repository

import com.wifind.app.data.model.Spot
import kotlinx.coroutines.flow.Flow

/**
 * Read side for campus spots (UI_SPEC §5). Screens depend on this interface
 * only; the fake implementation feeds build-order step 3, and step 7 swaps in
 * the Firestore-backed one (AGENTS.md architecture).
 */
interface SpotRepository {
    /**
     * Emits the full spot list. The flow is empty until the first load
     * finishes, which the ViewModels surface as a loading state.
     */
    fun observeSpots(): Flow<List<Spot>>
}
