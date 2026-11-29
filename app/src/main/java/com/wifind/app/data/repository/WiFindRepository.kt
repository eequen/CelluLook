package com.wifind.app.data.repository

import android.content.Context
import android.util.Log
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import com.wifind.app.data.model.ConnectivityReport
import com.wifind.app.data.model.Purpose
import com.wifind.app.data.model.Spot
import com.wifind.app.util.Constants
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.coroutines.resume

object WiFindRepository {

    private const val TAG = "WiFindRepository"

    class NotConfiguredException : IllegalStateException(
        "Firebase isn't set up yet. Add app/google-services.json and rebuild."
    )

    data class SubmitResult(val spotId: String, val isNewSpot: Boolean)

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    private var db: FirebaseFirestore? = null
    private var auth: FirebaseAuth? = null
    private var spotsListener: ListenerRegistration? = null
    private var reportsListener: ListenerRegistration? = null

    private val _configured = MutableStateFlow(false)
    val isConfigured: StateFlow<Boolean> = _configured.asStateFlow()

    private val _loading = MutableStateFlow(true)
    /** True until the first snapshot of spots and reports arrives. */
    val loading: StateFlow<Boolean> = _loading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    private val _spots = MutableStateFlow<List<Spot>>(emptyList())
    val spots: StateFlow<List<Spot>> = _spots.asStateFlow()

    private val _reports = MutableStateFlow<List<ConnectivityReport>>(emptyList())

    private var spotsLoaded = false
    private var reportsLoaded = false

    /** Every spot with its computed ratings, updated live. */
    val summaries: StateFlow<List<SpotSummary>> =
        combine(_spots, _reports) { spots, reports -> SpotStats.summarizeAll(spots, reports) }
            .stateIn(scope, SharingStarted.Eagerly, emptyList())

    /** Call once from Application.onCreate after Firebase is initialised. */
    fun start(context: Context) {
        if (db != null) return
        if (FirebaseApp.getApps(context).isEmpty()) {
            Log.w(TAG, "Firebase is not configured (no google-services.json).")
            _configured.value = false
            _loading.value = false
            return
        }
        db = FirebaseFirestore.getInstance()
        val firebaseAuth = FirebaseAuth.getInstance()
        auth = firebaseAuth
        _configured.value = true
        // Not signed in yet (first launch): show empty lists instead of a
        // spinner until sign-in finishes.
        if (firebaseAuth.currentUser == null) _loading.value = false
        // The security rules only allow signed-in users, so start listening
        // once the anonymous sign-in (started in WiFindApp) has finished.
        firebaseAuth.addAuthStateListener { a ->
            if (a.currentUser != null && spotsListener == null) listen()
        }
    }

    /** Anonymous uid, signing in first if needed. Throws if sign-in fails. */
    private suspend fun ensureUid(): String {
        val auth = auth ?: throw NotConfiguredException()
        auth.currentUser?.let { return it.uid }
        val user = withTimeoutOrNull(10_000) {
            suspendCancellableCoroutine<FirebaseUser?> { cont ->
                auth.signInAnonymously()
                    .addOnSuccessListener { if (cont.isActive) cont.resume(it.user) }
                    .addOnFailureListener { if (cont.isActive) cont.resume(null) }
            }
        }
        return user?.uid ?: throw IllegalStateException(
            "Couldn't sign in to save your rating. Check your connection and try again."
        )
    }

    private fun listen() {
        val db = db ?: return
        _loading.value = true
        spotsLoaded = false
        reportsLoaded = false
        spotsListener?.remove()
        reportsListener?.remove()

        spotsListener = db.collection(Constants.COLLECTION_SPOTS)
            .orderBy("name")
            .addSnapshotListener { snap, e ->
                if (e != null) {
                    Log.e(TAG, "spots listener failed", e)
                    _error.value = e.localizedMessage
                } else if (snap != null) {
                    _spots.value = snap.documents.mapNotNull { doc ->
                        runCatching { doc.toObject(Spot::class.java) }.getOrNull()
                    }
                    _error.value = null
                }
                spotsLoaded = true
                updateLoading()
            }

        reportsListener = db.collection(Constants.COLLECTION_REPORTS)
            .orderBy("createdEpochMs", Query.Direction.DESCENDING)
            .limit(Constants.MAX_REPORTS)
            .addSnapshotListener { snap, e ->
                if (e != null) {
                    Log.e(TAG, "reports listener failed", e)
                    _error.value = e.localizedMessage
                } else if (snap != null) {
                    _reports.value = snap.documents.mapNotNull { doc ->
                        runCatching { doc.toObject(ConnectivityReport::class.java) }.getOrNull()
                    }
                }
                reportsLoaded = true
                updateLoading()
            }
    }

    private fun updateLoading() {
        _loading.value = !(spotsLoaded && reportsLoaded)
    }

    /** Spots whose name contains [query], for search and name suggestions. */
    fun search(query: String, limit: Int = 6): List<Spot> {
        val key = Spot.keyOf(query)
        if (key.isEmpty()) return emptyList()
        return _spots.value
            .filter { key in it.nameKey }
            .sortedBy { if (it.nameKey.startsWith(key)) 0 else 1 }
            .take(limit)
    }

    fun findByName(name: String): Spot? {
        val key = Spot.keyOf(name)
        return _spots.value.firstOrNull { it.nameKey == key }
    }

    /**
     * Saves a report. If [spotName] matches an existing spot (ignoring case),
     * the report goes to that spot; otherwise a new spot is created at
     * [lat]/[lon] (the phone's location when the student tapped Submit).
     *
     * Signs in first if needed (the rules require it). The writes themselves
     * are not awaited: Firestore applies them to the local cache right
     * away (so the screens update instantly) and uploads them when online.
     */
    suspend fun submit(
        spotName: String,
        lat: Double?,
        lon: Double?,
        test: ConnectivityReport,
        ratings: Map<Purpose, Int>,
    ): SubmitResult {
        val db = db ?: throw NotConfiguredException()
        val uid = ensureUid()
        val now = System.currentTimeMillis()

        val existing = findByName(spotName)
        val spotId: String
        if (existing != null) {
            spotId = existing.id
            val bssid = test.wifiBssid
            if (bssid != null && bssid !in existing.knownBssids) {
                db.collection(Constants.COLLECTION_SPOTS).document(spotId)
                    .update("knownBssids", FieldValue.arrayUnion(bssid))
                    .addOnFailureListener { Log.e(TAG, "bssid update failed", it) }
            }
        } else {
            val ref = db.collection(Constants.COLLECTION_SPOTS).document()
            spotId = ref.id
            val spot = Spot(
                name = spotName.trim().replace(Regex("\\s+"), " "),
                nameKey = Spot.keyOf(spotName),
                lat = lat,
                lon = lon,
                knownBssids = listOfNotNull(test.wifiBssid),
                createdBy = uid,
                createdEpochMs = now,
            )
            ref.set(spot).addOnFailureListener { Log.e(TAG, "spot save failed", it) }
        }

        val reportRef = db.collection(Constants.COLLECTION_REPORTS).document()
        val report = ConnectivityReport.withRatings(test, ratings)
            .copy(id = "", spotId = spotId, uid = uid, createdEpochMs = now, serverTime = null)
        reportRef.set(report).addOnFailureListener { Log.e(TAG, "report save failed", it) }

        return SubmitResult(spotId = spotId, isNewSpot = existing == null)
    }
}