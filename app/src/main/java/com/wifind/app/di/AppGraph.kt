package com.wifind.app.di

import com.google.firebase.Firebase
import com.google.firebase.firestore.firestore
import com.wifind.app.data.remote.FirestoreDataSource
import com.wifind.app.data.repository.FirestoreReportFeedRepository
import com.wifind.app.data.repository.FakeSpotRepository
import com.wifind.app.data.repository.ReportFeedRepository
import com.wifind.app.data.repository.SpotRepository

/**
 * Tiny manual dependency container — no DI library (AGENTS.md: ask before
 * adding one). ViewModels take their dependencies from here in their
 * `viewModel(initializer = ...)` call, and tests construct the ViewModels
 * with fakes directly.
 */
object AppGraph {
    /** Step 7 replaces this with the Firestore-backed SpotRepository. */
    val spotRepository: SpotRepository = FakeSpotRepository()

    val reportFeedRepository: ReportFeedRepository =
        FirestoreReportFeedRepository(FirestoreDataSource(Firebase.firestore))
}
