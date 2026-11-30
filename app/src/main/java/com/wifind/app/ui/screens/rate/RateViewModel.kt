package com.wifind.app.ui.screens.rate

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.wifind.app.data.model.Area
import com.wifind.app.data.model.Carrier
import com.wifind.app.data.model.NetworkGen
import com.wifind.app.data.model.Purpose
import com.wifind.app.data.model.Transport
import com.wifind.app.data.repository.WiFindRepository
import com.wifind.app.device.LocationHelper
import com.wifind.app.device.TestResult
import com.wifind.app.ui.state.SharedState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class RateViewModel(app: Application) : AndroidViewModel(app) {

    data class UiState(
        val locationName: String = "",
        val checked: Set<Purpose> = emptySet(),
        val stars: Map<Purpose, Int> = emptyMap(),
        val nameError: String? = null,
        val ratingError: String? = null,
        val submitError: String? = null,
        val submitting: Boolean = false,
        val manualCarrier: Carrier? = null,
        val manualGen: NetworkGen? = null,
        // New: Area/Detail fields
        val areaId: String? = null,
        val areaName: String? = null,
        val detail: String? = "",
        val areas: List<Area> = emptyList(),
        val nearestArea: Area? = null,
        val showNewAreaDialog: Boolean = false,
    )

    private val location = LocationHelper(app)

    private val _ui = MutableStateFlow(UiState())
    val ui: StateFlow<UiState> = _ui.asStateFlow()

    fun setName(name: String) = _ui.update { it.copy(locationName = name, nameError = null, submitError = null) }

    fun toggle(p: Purpose) = _ui.update {
        val checked = if (p in it.checked) it.checked - p else it.checked + p
        it.copy(checked = checked, stars = it.stars.filterKeys { k -> k in checked }, ratingError = null)
    }

    fun setStars(p: Purpose, value: Int) = _ui.update {
        it.copy(checked = it.checked + p, stars = it.stars + (p to value), ratingError = null)
    }

    fun setManualCarrier(c: Carrier) = _ui.update { it.copy(manualCarrier = c) }

    fun setManualGen(g: NetworkGen) = _ui.update { it.copy(manualGen = g) }

    fun setArea(area: Area?) = _ui.update { 
        it.copy(
            areaId = area?.id, 
            areaName = area?.name,
            detail = if (area != null && area != it.nearestArea) "" else it.detail
        ) 
    }

    fun setDetail(detail: String) = _ui.update { it.copy(detail = detail) }

    fun setShowNewAreaDialog(show: Boolean) = _ui.update { it.copy(showNewAreaDialog = show) }

    fun canPinSpots(): Boolean = location.canPinSpots()

    /** Find nearest area from the list within 30m. */
    fun findNearestArea(lat: Double, lon: Double, areas: List<Area>): Area? {
        if (areas.none { it.hasLocation }) return null
        var nearest: Area? = null
        var nearestDist = 30.0 + 1.0
        for (area in areas) {
            if (!area.hasLocation) continue
            val d = distanceMeters(lat, lon, area.lat!!, area.lon!!)
            if (d < nearestDist) {
                nearestDist = d
                nearest = area
            }
        }
        return if (nearestDist <= 30.0) nearest else null
    }

    private fun distanceMeters(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val R = 6371000.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
                Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) *
                Math.sin(dLon / 2) * Math.sin(dLon / 2)
        val c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a))
        return R * c
    }

    fun submit(onDone: (isNewSpot: Boolean) -> Unit) {
        val s = _ui.value
        if (s.submitting) return
        val test = SharedState.lastTest.value

        val nameError = if (s.locationName.isBlank()) "Enter a location name" else null
        val ratingError = when {
            s.checked.isEmpty() -> "Select at least one task you tried here"
            s.checked.any { (s.stars[it] ?: 0) == 0 } -> "Give a star rating for each task you selected"
            else -> null
        }
        if (nameError != null || ratingError != null) {
            _ui.update { it.copy(nameError = nameError, ratingError = ratingError) }
            return
        }
        if (test == null) {
            _ui.update { it.copy(submitError = "Run a connection test first, then add the location.") }
            return
        }

        _ui.update { it.copy(submitting = true, submitError = null) }
        viewModelScope.launch {
            try {
                val isNew = WiFindRepository.findByName(s.locationName) == null
                val here = if (isNew) location.current() else null
                val testWithManual = withManualNetwork(test, s)
                val result = WiFindRepository.submit(
                    spotName = s.locationName,
                    lat = here?.latitude,
                    lon = here?.longitude,
                    test = testWithManual.report,
                    ratings = s.stars.filterKeys { it in s.checked },
                    areaId = s.areaId,
                    area = s.areaName,
                    detail = s.detail,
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