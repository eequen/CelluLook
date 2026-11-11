package com.wifind.app.di

import android.content.Context
import com.google.firebase.Firebase
import com.google.firebase.firestore.firestore
import com.wifind.app.data.model.Spot
import com.wifind.app.device.CellularReader
import com.wifind.app.device.ConnectionTester
import com.wifind.app.device.ManualNetworkInput
import com.wifind.app.device.NetworkMonitor
import com.wifind.app.device.SpeedTestRunner
import com.wifind.app.device.WifiReader
import com.wifind.app.data.remote.FirestoreDataSource
import com.wifind.app.data.repository.FirestoreReportFeedRepository
import com.wifind.app.data.repository.FakeSpotRepository
import com.wifind.app.data.repository.ReportFeedRepository
import com.wifind.app.data.repository.SpotRepository
import kotlinx.coroutines.flow.MutableStateFlow

/**
 * Tiny manual dependency container — no DI library (AGENTS.md: ask before
 * adding one). ViewModels take their dependencies from here in their
 * `viewModel(initializer = ...)` call, and tests construct the ViewModels
 * with fakes directly.
 */
object AppGraph {

    private lateinit var appContext: Context

    /** Called once from WiFindApp.onCreate; the device wrappers need a Context. */
    fun init(context: Context) {
        appContext = context.applicationContext
    }

    /** Step 7 replaces this with the Firestore-backed SpotRepository. */
    val spotRepository: SpotRepository = FakeSpotRepository()

    val reportFeedRepository: ReportFeedRepository =
        FirestoreReportFeedRepository(FirestoreDataSource(Firebase.firestore))

    // --- Real device data (step 6, UI_SPEC §5.1, §7) ---

    val networkMonitor: NetworkMonitor by lazy { NetworkMonitor(appContext) }
    val wifiReader: WifiReader by lazy { WifiReader(appContext) }
    val cellularReader: CellularReader by lazy { CellularReader(appContext) }
    val speedTestRunner: SpeedTestRunner by lazy { SpeedTestRunner() }

    /** Speed test with the offline pre-check, shared by Home and the rate step. */
    val connectionTester: ConnectionTester by lazy {
        ConnectionTester(
            currentTransport = networkMonitor::currentTransport,
            test = speedTestRunner::run,
        )
    }

    /**
     * Manual carrier/network-type entry (§7), shared by the Home connection
     * card and the rate-step snapshot so both show the same fallback values.
     */
    val manualNetworkInput = MutableStateFlow(ManualNetworkInput())

    /**
     * Spot preselected by Home's "Add to a report" (§9.3): consumed by the
     * report flow's first screen, then cleared so it applies only once.
     */
    val pendingReportSpot = MutableStateFlow<Spot?>(null)
}
