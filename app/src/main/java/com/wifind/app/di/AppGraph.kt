package com.wifind.app.di

import android.content.Context
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.firestore
import androidx.room.Room
import com.wifind.app.data.local.CampusGeo
import com.wifind.app.data.local.CampusGeoParser
import com.wifind.app.data.local.WiFindDatabase
import com.wifind.app.data.model.Spot
import com.wifind.app.device.CellularReader
import com.wifind.app.device.ConnectionTester
import com.wifind.app.device.LocationReader
import com.wifind.app.device.ManualNetworkInput
import com.wifind.app.device.NetworkMonitor
import com.wifind.app.device.SpeedResult
import com.wifind.app.device.SpeedTestRunner
import com.wifind.app.device.WifiReader
import com.wifind.app.data.remote.FirestoreDataSource
import com.wifind.app.data.remote.AuthDataSource
import com.wifind.app.data.repository.FirestoreReportFeedRepository
import com.wifind.app.data.repository.FakeSpotRepository
import com.wifind.app.data.repository.ReportRepository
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

    private val database: WiFindDatabase by lazy {
        Room.databaseBuilder(appContext, WiFindDatabase::class.java, "wifind.db").build()
    }

    val reportRepository: ReportRepository by lazy {
        ReportRepository(
            context = appContext,
            firestore = FirestoreDataSource(Firebase.firestore),
            auth = AuthDataSource(Firebase.auth),
            queue = database.queuedReportDao(),
        )
    }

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

    /**
     * Spot whose detail card the Spots tab should open (Home's recommended
     * cards, mockup page 12 -> page 4); consumed once on entry, then cleared.
     */
    val pendingSpotDetail = MutableStateFlow<String?>(null)

    /**
     * Speed-test result carried from the Spots results panel into the report
     * flow's rate step (mockup page 6 -> page 7); consumed once, then cleared.
     */
    val pendingSpeedResult = MutableStateFlow<SpeedResult?>(null)

    // --- Campus map + GPS matching (step 8, AGENTS.md approved 2026-11-18) ---

    /** Campus boundary for the Spots map (asset: OSM polygon until the team's KML lands). */
    val campusGeo: CampusGeo by lazy {
        appContext.assets.open("campus/alangilan.json").bufferedReader().use {
            CampusGeoParser.parse(it.readText())
        }
    }

    /** GPS fix for spot matching; null (denied/no fix) falls back to manual selection. */
    val locationReader: LocationReader by lazy { LocationReader(appContext) }
}
