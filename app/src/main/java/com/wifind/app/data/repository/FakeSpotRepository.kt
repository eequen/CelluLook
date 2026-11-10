package com.wifind.app.data.repository

import com.wifind.app.data.local.SeedSpots
import com.wifind.app.data.model.Spot
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

/**
 * Local fake data behind [SpotRepository] (build-order step 3, UI_SPEC §10).
 * The delay keeps the loading skeleton (§7) visible for development.
 * Replaced by the Firestore-backed repository in step 7 — no fake data ships
 * in the final build.
 */
class FakeSpotRepository(
    private val spots: List<Spot> = SeedSpots.spots,
    private val loadDelayMs: Long = 400,
) : SpotRepository {
    override fun observeSpots(): Flow<List<Spot>> = flow {
        delay(loadDelayMs)
        emit(spots)
    }
}
