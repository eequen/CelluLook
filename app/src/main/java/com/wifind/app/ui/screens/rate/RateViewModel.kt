package com.wifind.app.ui.screens.rate

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.wifind.app.data.model.Area
import com.wifind.app.data.model.Carrier
import com.wifind.app.data.model.NetworkGen
import com.wifind.app.data.model.Purpose
import com.wifind.app.data.model.Spot
import com.wifind.app.data.model.Transport
import com.wifind.app.data.repository.AreaMatcher
import com.wifind.app.data.repository.WiFindRepository
import com.wifind.app.device.LocationHelper
import com.wifind.app.device.TestResult
import com.wifind.app.ui.state.SharedState
import com.wifind.app.util.CampusGeo
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class RateViewModel(app: Application) : AndroidViewModel(app) {

    /** Where the phone is, as far as rating is concerned. */
    enum class Place { CHECKING, NO_LOCATION, OUTSIDE, ON_CAMPUS }

    data class UiState(
        val checked: Set<Purpose> = emptySet(),
        val stars: Map<Purpose, Int> = emptyMap(),
        val areaError: String? = null,
        val ratingError: String? = null,
        val submitError: String? = null,
        val submitting: Boolean = false,
        val manualCarrier: Carrier? = null,
        val manualGen: NetworkGen? = null,
        val areaId: String? = null,
        val areaName: String? = null,
        val detail: String = "",
        /** An existing spot the student tapped. Its name is used as is. */
        val pickedSpot: Spot? = null,
        /** The phone's position, used to sort and auto-select areas. */
        val hereLat: Double? = null,
        val hereLon: Double? = null,
        val hereAccuracy: Float? = null,
        val creatingArea: Boolean = false,
        val showNewAreaDialog: Boolean = false,
        val place: Place = Place.CHECKING,
        /** Closest area and how far it is. Drives "You're 20 m from Cafeteria". */
        val nearest: AreaMatcher.Nearest? = null,
        /** A friendly note (not an error), e.g. "You're already at Cafeteria". */
        val areaNotice: String? = null,
    ) {
        /** Adding spots and rating are only allowed on campus. */
        val canRate: Boolean get() = place == Place.ON_CAMPUS

        /** Name of the spot that will be rated, or null if nothing is chosen yet. */
        val spotName: String?
            get() = pickedSpot?.name ?: areaName?.let { AreaMatcher.spotName(it, detail) }
    }

    private val location = LocationHelper(app)

    private val _ui = MutableStateFlow(UiState())
    val ui: StateFlow<UiState> = _ui.asStateFlow()

    fun toggle(p: Purpose) = _ui.update {
        val checked = if (p in it.checked) it.checked - p else it.checked + p
        it.copy(checked = checked, stars = it.stars.filterKeys { k -> k in checked }, ratingError = null)
    }

    fun setStars(p: Purpose, value: Int) = _ui.update {
        it.copy(checked = it.checked + p, stars = it.stars + (p to value), ratingError = null)
    }

    fun setManualCarrier(c: Carrier) = _ui.update { it.copy(manualCarrier = c) }

    fun setManualGen(g: NetworkGen) = _ui.update { it.copy(manualGen = g) }

    fun setArea(area: Area) = _ui.update {
        it.copy(
            areaId = area.id,
            areaName = area.name,
            detail = it.detail.take(AreaMatcher.maxDetailLength(area.name)),
            pickedSpot = null,
            areaError = null,
            areaNotice = null,
            submitError = null,
        )
    }

    fun setDetail(detail: String) = _ui.update {
        val max = it.areaName?.let { name -> AreaMatcher.maxDetailLength(name) } ?: AreaMatcher.MAX_SPOT_NAME
        it.copy(detail = detail.take(max), pickedSpot = null, submitError = null)
    }

    /** Rate an existing spot (from the list or from "Did you mean...?"). */
    fun pickSpot(spot: Spot) = _ui.update {
        it.copy(
            pickedSpot = spot,
            areaId = spot.areaId,
            areaName = spot.area,
            detail = spot.detail.orEmpty(),
            areaError = null,
            submitError = null,
        )
    }

    fun setShowNewAreaDialog(show: Boolean) = _ui.update { it.copy(showNewAreaDialog = show) }

    fun canPinSpots(): Boolean = location.canPinSpots() && location.isLocationOn()

    /** Gets the current position, checks it is on campus, then auto-selects an area. */
    fun locate() {
        viewModelScope.launch {
            if (!location.canPinSpots() || !location.isLocationOn()) {
                _ui.update { it.copy(place = Place.NO_LOCATION) }
                return@launch
            }
            val here = location.current()
            if (here == null) {
                _ui.update { it.copy(place = Place.NO_LOCATION) }
                return@launch
            }
            _ui.update {
                it.copy(
                    hereLat = here.latitude,
                    hereLon = here.longitude,
                    hereAccuracy = if (here.hasAccuracy()) here.accuracy else null,
                    place = if (CampusGeo.contains(here.latitude, here.longitude)) Place.ON_CAMPUS else Place.OUTSIDE,
                )
            }
            autoSelectArea()
        }
    }

    /**
     * Updates the nearest area, and picks it when it is within 30 m. Only on campus.
     * Never replaces a choice already made.
     */
    fun autoSelectArea() {
        val s = _ui.value
        val lat = s.hereLat ?: return
        val lon = s.hereLon ?: return
        val areas = WiFindRepository.areas.value
        _ui.update { it.copy(nearest = AreaMatcher.nearest(areas, lat, lon)) }
        if (!s.canRate || s.areaId != null || s.pickedSpot != null) return
        AreaMatcher.autoSelect(areas, lat, lon, s.hereAccuracy)?.let { setArea(it) }
    }

    /**
     * "+ New area": reuses an area with the same name. Otherwise, only on campus, and
     * never when an existing area is already within 30 m (that one is selected instead).
     */
    fun addArea(name: String) {
        val key = Area.keyOf(name)
        val existing = WiFindRepository.areas.value.firstOrNull { it.nameKey == key }
        if (existing != null) {
            setArea(existing)
            return
        }
        if (_ui.value.creatingArea) return
        _ui.update { it.copy(creatingArea = true, areaError = null, areaNotice = null) }
        viewModelScope.launch {
            try {
                val here = location.current()
                if (here == null) {
                    _ui.update { it.copy(areaError = "Turn on location to add a new area.") }
                } else if (!CampusGeo.contains(here.latitude, here.longitude)) {
                    _ui.update { it.copy(place = Place.OUTSIDE, areaError = OUTSIDE_MESSAGE) }
                } else {
                    val nearby = AreaMatcher
                        .nearest(WiFindRepository.areas.value, here.latitude, here.longitude)
                        ?.takeIf { it.proximity == AreaMatcher.Proximity.AT }
                    if (nearby != null) {
                        setArea(nearby.area)
                        _ui.update {
                            it.copy(areaNotice = "You're already at ${nearby.area.name}, so we selected it instead of making a new area.")
                        }
                    } else {
                        val area = WiFindRepository.createArea(name, here.latitude, here.longitude)
                        if (area != null) setArea(area)
                        else _ui.update { it.copy(areaError = "Couldn't add the area. Try again.") }
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _ui.update { it.copy(areaError = "Couldn't add the area. Try again.") }
            } finally {
                _ui.update { it.copy(creatingArea = false) }
            }
        }
    }

    fun submit(onDone: (isNewSpot: Boolean) -> Unit) {
        val s = _ui.value
        if (s.submitting || s.creatingArea) return
        if (!s.canRate) {
            _ui.update {
                it.copy(
                    submitError = when (it.place) {
                        Place.OUTSIDE -> OUTSIDE_MESSAGE
                        Place.CHECKING -> "Still checking your location. Try again in a moment."
                        else -> "Turn on location to rate."
                    },
                )
            }
            return
        }
        val test = SharedState.lastTest.value

        val spotName = s.spotName
        val areaError = if (spotName == null) "Choose an area or add a new one" else null
        val ratingError = when {
            s.checked.isEmpty() -> "Select at least one task you tried here"
            s.checked.any { (s.stars[it] ?: 0) == 0 } -> "Give a star rating for each task you selected"
            else -> null
        }
        if (spotName == null || ratingError != null) {
            _ui.update { it.copy(areaError = areaError, ratingError = ratingError) }
            return
        }
        if (test == null) {
            _ui.update { it.copy(submitError = "Run a connection test first, then add the location.") }
            return
        }

        // Only mobile data tests can be rated. The UI hides Submit on Wi-Fi; this is the backstop.
        if (test.report.transport == Transport.WIFI || test.report.carrier == Carrier.WIFI) {
            _ui.update { it.copy(submitError = "You're on Wi-Fi. Turn off Wi-Fi, test again on mobile data, then rate.") }
            return
        }

        _ui.update { it.copy(submitting = true, submitError = null) }
        viewModelScope.launch {
            try {
                // Check again at the moment of submitting: the student may have walked off campus
                val now = location.current() ?: throw IllegalStateException("Turn on location to rate.")
                if (!CampusGeo.contains(now.latitude, now.longitude)) {
                    _ui.update { it.copy(place = Place.OUTSIDE) }
                    throw IllegalStateException(OUTSIDE_MESSAGE)
                }
                // You can only rate the area you are actually at (within 60 m)
                val chosenAreaId = s.pickedSpot?.areaId ?: s.areaId
                val chosenArea = chosenAreaId?.let { id -> WiFindRepository.areas.value.firstOrNull { it.id == id } }
                if (chosenArea != null && !AreaMatcher.isInRange(chosenArea, now.latitude, now.longitude)) {
                    val m = AreaMatcher.distanceMeters(now.latitude, now.longitude, chosenArea.lat!!, chosenArea.lon!!)
                    throw IllegalStateException(
                        "You're ${AreaMatcher.formatDistance(m)} from ${chosenArea.name}. " +
                            "Get within ${AreaMatcher.SUGGEST_METERS.toInt()} m of it to rate it."
                    )
                }
                val existing = WiFindRepository.findByName(spotName)
                val here = if (existing == null) now else null
                // Do not move an existing spot that already belongs to an area
                val setAreaFields = existing == null || existing.areaId == null
                val testWithManual = withManualNetwork(test, s)
                val result = WiFindRepository.submit(
                    spotName = spotName,
                    lat = here?.latitude,
                    lon = here?.longitude,
                    test = testWithManual.report,
                    ratings = s.stars.filterKeys { it in s.checked },
                    areaId = if (setAreaFields) s.areaId else null,
                    area = if (setAreaFields) s.areaName else null,
                    detail = if (setAreaFields) s.detail.trim().ifEmpty { null } else null,
                )
                SharedState.lastTest.value = null
                _ui.value = UiState()
                onDone(result.isNewSpot)
            } catch (e: CancellationException) {
                throw e
            } catch (e: IllegalStateException) {
                _ui.update { it.copy(submitting = false, submitError = e.message) }
            } catch (e: Exception) {
                _ui.update { it.copy(submitting = false, submitError = "Couldn't save your rating. Try again.") }
            }
        }
    }
}

private const val OUTSIDE_MESSAGE = "You're outside the campus. You can only add areas and rate while you're on campus."

fun needsManualCarrier(test: TestResult): Boolean =
    test.report.transport != Transport.WIFI && test.report.carrier == Carrier.UNKNOWN

fun needsManualGen(test: TestResult): Boolean =
    test.report.transport != Transport.WIFI && test.report.networkGen == NetworkGen.UNKNOWN

fun withManualNetwork(test: TestResult, ui: RateViewModel.UiState): TestResult {
    if (test.report.transport == Transport.WIFI) return test
    val report = test.report.copy(
        carrier = if (test.report.carrier == Carrier.UNKNOWN) ui.manualCarrier ?: Carrier.UNKNOWN else test.report.carrier,
        networkGen = if (test.report.networkGen == NetworkGen.UNKNOWN) ui.manualGen ?: NetworkGen.UNKNOWN else test.report.networkGen,
    )
    return TestResult(report)
}
