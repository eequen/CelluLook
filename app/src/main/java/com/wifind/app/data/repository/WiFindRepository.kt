package com.wifind.app.data.repository

import android.content.Context
import android.content.Intent
import android.util.Log
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.tasks.Task
import com.google.android.gms.tasks.Tasks
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.AuthCredential
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import com.wifind.app.data.model.Area
import com.wifind.app.data.model.Carrier
import com.wifind.app.data.model.ConnectivityReport
import com.wifind.app.data.model.Purpose
import com.wifind.app.data.model.Spot
import com.wifind.app.data.model.Transport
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
import kotlinx.coroutines.withContext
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
    private var googleSignInClient: GoogleSignInClient? = null
    private var spotsListener: ListenerRegistration? = null
    private var reportsListener: ListenerRegistration? = null
    private var areasListener: ListenerRegistration? = null
    /** The uid the Firestore listeners are currently attached for. */
    private var listenUid: String? = null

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
    val reports: StateFlow<List<ConnectivityReport>> = _reports.asStateFlow()

    private val _areas = MutableStateFlow<List<Area>>(emptyList())
    val areas: StateFlow<List<Area>> = _areas.asStateFlow()

    private var spotsLoaded = false
    private var reportsLoaded = false
    private var areasLoaded = false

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

        // Google Sign-In client
        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken(context.getString(com.wifind.app.R.string.default_web_client_id))
            .requestEmail()
            .build()
        googleSignInClient = GoogleSignIn.getClient(context, gso)

        // Not signed in yet (first launch): show empty lists instead of a
        // spinner until sign-in finishes.
        if (firebaseAuth.currentUser == null) _loading.value = false
        // The security rules only allow signed-in users. Re-attach the
        // listeners whenever the uid changes (anonymous -> Google link), so a
        // stale auth token can't leave the screens stuck on PERMISSION_DENIED.
        firebaseAuth.addAuthStateListener { a ->
            val uid = a.currentUser?.uid
            if (uid == null) {
                // Signed out: forget the uid so signing back in re-attaches the listeners
                listenUid = null
            } else if (uid != listenUid) {
                listenUid = uid
                listen()
            }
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

    /**
     * Guest mode: make sure there is an anonymous account so the student can
     * read spots and ratings. Returns true when someone is signed in.
     * Guests cannot write (see firestore.rules).
     */
    suspend fun continueAsGuest(): Boolean {
        return try {
            ensureUid()
            true
        } catch (e: Exception) {
            Log.e(TAG, "Guest sign-in failed", e)
            false
        }
    }

    /** Launch the Google Sign-In flow from the UI with an Activity Result launcher. */
    fun googleSignInIntent(): Intent? = googleSignInClient?.signInIntent

    /**
     * Finish Google Sign-In from the activity result and link the credential
     * to the current anonymous account (preserving the uid and ratings history).
     */
    suspend fun completeGoogleSignIn(data: Intent?): FirebaseUser? = withContext(Dispatchers.IO) {
        val intent = data ?: return@withContext null
        val account = try {
            Tasks.await(GoogleSignIn.getSignedInAccountFromIntent(intent))
        } catch (e: Exception) {
            Log.e(TAG, "Google Sign-In failed", e)
            return@withContext null
        }
        val idToken = account.idToken ?: return@withContext null
        val user = linkOrSignInWithGoogle(idToken)
        // Force a fresh token so the security rules see the Google account (not "anonymous")
        if (user != null) {
            try {
                Tasks.await(user.getIdToken(true))
            } catch (e: Exception) {
                Log.w(TAG, "Token refresh after sign-in failed", e)
            }
        }
        user
    }

    /** Link Google credential to current (anonymous) user, or sign in if no current user. */
    suspend fun linkOrSignInWithGoogle(idToken: String): FirebaseUser? = suspendCancellableCoroutine { cont ->
        val auth = auth ?: return@suspendCancellableCoroutine cont.resume(null)
        val credential = GoogleAuthProvider.getCredential(idToken, null)
        val currentUser = auth.currentUser
        if (currentUser != null) {
            currentUser.linkWithCredential(credential)
                .addOnSuccessListener { result ->
                    if (cont.isActive) cont.resume(result.user)
                }
                .addOnFailureListener { e ->
                    // If linking fails (e.g., credential already linked), try sign in
                    auth.signInWithCredential(credential)
                        .addOnSuccessListener { result ->
                            if (cont.isActive) cont.resume(result.user)
                        }
                        .addOnFailureListener {
                            if (cont.isActive) cont.resume(null)
                        }
                }
        } else {
            auth.signInWithCredential(credential)
                .addOnSuccessListener { result ->
                    if (cont.isActive) cont.resume(result.user)
                }
                .addOnFailureListener {
                    if (cont.isActive) cont.resume(null)
                }
        }
    }

    /**
     * Sign out the current user and clear the cached data on screen.
     * The Firestore listeners are removed because the rules need a signed-in user.
     * They are attached again by the auth state listener after the next sign-in.
     */
    suspend fun signOut() {
        val auth = auth ?: return
        spotsListener?.remove()
        reportsListener?.remove()
        areasListener?.remove()
        spotsListener = null
        reportsListener = null
        areasListener = null
        _spots.value = emptyList()
        _reports.value = emptyList()
        _areas.value = emptyList()
        _error.value = null
        spotsLoaded = false
        reportsLoaded = false
        areasLoaded = false
        _loading.value = false
        listenUid = null
        profileCache.clear()
        googleSignInClient?.signOut()
        auth.signOut()
    }

    private val profileCache = HashMap<String, UserProfile>()

    /** Last known profile of this user, so Profile can show the name right away. */
    fun cachedProfile(uid: String): UserProfile? = profileCache[uid]

    /** Saved profile name. first/last can be blank for profiles saved before the split. */
    data class UserProfile(val firstName: String, val lastName: String, val displayName: String)

    /**
     * Reads users/{uid}. Returns null when the read FAILED (offline, no cache),
     * and a profile with a blank displayName when the document does not exist.
     */
    suspend fun getUserProfile(uid: String): UserProfile? = suspendCancellableCoroutine { cont ->
        val db = db ?: return@suspendCancellableCoroutine cont.resume(null)
        db.collection("users").document(uid).get()
            .addOnSuccessListener { doc ->
                val display = doc.getString("displayName") ?: doc.getString("name") ?: ""
                val profile = UserProfile(
                    firstName = doc.getString("firstName") ?: "",
                    lastName = doc.getString("lastName") ?: "",
                    displayName = display,
                )
                if (display.isNotBlank()) profileCache[uid] = profile
                if (cont.isActive) cont.resume(profile)
            }
            .addOnFailureListener { if (cont.isActive) cont.resume(null) }
    }

    /** Get current user's display name from Firestore users collection. */
    suspend fun getUserName(uid: String): String? = getUserProfile(uid)?.displayName

    /**
     * Save the name. Returns true when Firestore accepted the write.
     * displayName ("First Last", max 30) is what firestore.rules checks;
     * firstName and lastName are kept so the edit form can be pre-filled.
     */
    suspend fun saveUserName(uid: String, firstName: String, lastName: String): Boolean =
        suspendCancellableCoroutine { cont ->
            val db = db ?: return@suspendCancellableCoroutine cont.resume(false)
            val first = firstName.trim().replace(Regex("\\s+"), " ").take(15)
            val last = lastName.trim().replace(Regex("\\s+"), " ").take(14)
            db.collection("users").document(uid).set(
                mapOf(
                    "displayName" to "$first $last".trim().take(30),
                    "firstName" to first,
                    "lastName" to last,
                    "updatedEpochMs" to System.currentTimeMillis(),
                ),
                com.google.firebase.firestore.SetOptions.merge(),
            )
                .addOnSuccessListener {
                    profileCache[uid] = UserProfile(first, last, "$first $last".trim().take(30))
                    if (cont.isActive) cont.resume(true)
                }
                .addOnFailureListener { if (cont.isActive) cont.resume(false) }
        }

    /** Re-attach the Firestore listeners (used by the retry UI). */
    fun refresh() { listen() }

    private fun listen() {
        val db = db ?: return
        _loading.value = true
        spotsLoaded = false
        reportsLoaded = false
        areasLoaded = false
        spotsListener?.remove()
        reportsListener?.remove()
        areasListener?.remove()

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

        areasListener = db.collection("areas")
            .orderBy("name")
            .addSnapshotListener { snap, e ->
                if (e != null) {
                    Log.e(TAG, "areas listener failed", e)
                } else if (snap != null) {
                    _areas.value = snap.documents.mapNotNull { doc ->
                        runCatching { doc.toObject(Area::class.java) }.getOrNull()
                    }
                }
                areasLoaded = true
                updateLoading()
            }
    }

    private fun updateLoading() {
        _loading.value = !(spotsLoaded && reportsLoaded && areasLoaded)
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

    fun findSpotById(spotId: String): Spot? =
        _spots.value.firstOrNull { it.id == spotId }

    /** Find nearest area within 30m of given lat/lon. */
    fun findNearestArea(lat: Double, lon: Double, maxMeters: Double = 30.0): Area? {
        if (!_areas.value.any { it.hasLocation }) return null
        var nearest: Area? = null
        var nearestDist = maxMeters + 1.0
        for (area in _areas.value) {
            if (!area.hasLocation) continue
            val d = distanceMeters(lat, lon, area.lat!!, area.lon!!)
            if (d < nearestDist) {
                nearestDist = d
                nearest = area
            }
        }
        return if (nearestDist <= maxMeters) nearest else null
    }

    private fun distanceMeters(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val R = 6371000.0 // Earth radius in meters
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
                Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) *
                Math.sin(dLon / 2) * Math.sin(dLon / 2)
        val c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a))
        return R * c
    }

    /**
     * Create a new area and return it right away. Like submit(), the write is not
     * awaited, so it also works offline and uploads later.
     */
    suspend fun createArea(name: String, lat: Double, lon: Double): Area? {
        val db = db ?: return null
        val uid = ensureUid()
        val ref = db.collection("areas").document()
        val area = Area(
            id = ref.id,
            name = name.trim().replace(Regex("\\s+"), " "),
            nameKey = Area.keyOf(name),
            lat = lat,
            lon = lon,
            createdBy = uid,
            createdEpochMs = System.currentTimeMillis(),
        )
        ref.set(area).addOnFailureListener { Log.e(TAG, "create area failed", it) }
        return area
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
        areaId: String? = null,
        area: String? = null,
        detail: String? = null,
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
            // Update area/detail if provided
            if (areaId != null || area != null || detail != null) {
                val updates = mutableMapOf<String, Any>()
                if (areaId != null) updates["areaId"] = areaId
                if (area != null) updates["area"] = area
                if (detail != null) updates["detail"] = detail
                if (updates.isNotEmpty()) {
                    db.collection(Constants.COLLECTION_SPOTS).document(spotId)
                        .update(updates)
                        .addOnFailureListener { Log.e(TAG, "spot area/detail update failed", it) }
                }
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
                areaId = areaId,
                area = area,
                detail = detail,
            )
            ref.set(spot).addOnFailureListener { Log.e(TAG, "spot save failed", it) }
        }

        val reportRef = db.collection(Constants.COLLECTION_REPORTS).document()
        val report = ConnectivityReport.withRatings(test, ratings)
            .copy(id = "", spotId = spotId, uid = uid, createdEpochMs = now, serverTime = null)
        reportRef.set(report).addOnFailureListener { Log.e(TAG, "report save failed", it) }

        return SubmitResult(spotId = spotId, isNewSpot = existing == null)
    }

    /** Get reports by current user for Profile history. */
    fun userReports(uid: String): List<ConnectivityReport> =
        _reports.value.filter { it.uid == uid }.sortedByDescending { it.createdEpochMs }

    /** Delete a user's report. Returns true when Firestore accepted it. */
    suspend fun deleteReport(reportId: String): Boolean = suspendCancellableCoroutine { cont ->
        val db = db ?: return@suspendCancellableCoroutine cont.resume(false)
        db.collection(Constants.COLLECTION_REPORTS).document(reportId).delete()
            .addOnSuccessListener { if (cont.isActive) cont.resume(true) }
            .addOnFailureListener { if (cont.isActive) cont.resume(false) }
    }

    /**
     * Update the star ratings of the user's own report (0..5 each) and stamp
     * updatedEpochMs. Only these fields change, as firestore.rules requires.
     * Returns true when Firestore accepted the write.
     */
    suspend fun updateReportRatings(reportId: String, ratings: Map<Purpose, Int>): Boolean =
        suspendCancellableCoroutine { cont ->
            val db = db ?: return@suspendCancellableCoroutine cont.resume(false)
            val updates = HashMap<String, Any>()
            ratings.forEach { (purpose, stars) ->
                val field = when (purpose) {
                    Purpose.STREAMING -> "ratingStreaming"
                    Purpose.ONLINE_CLASS -> "ratingOnlineClasses"
                    Purpose.UPLOADING -> "ratingUpload"
                    Purpose.DOWNLOADING -> "ratingDownload"
                    Purpose.BROWSING -> "ratingBrowsing"
                }
                updates[field] = stars.coerceIn(0, 5)
            }
            updates["updatedEpochMs"] = System.currentTimeMillis()
            db.collection(Constants.COLLECTION_REPORTS).document(reportId).update(updates)
                .addOnSuccessListener { if (cont.isActive) cont.resume(true) }
                .addOnFailureListener { if (cont.isActive) cont.resume(false) }
        }
}
