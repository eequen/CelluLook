package com.wifind.app.ui.screens.spots

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.wifind.app.data.model.Carrier
import com.wifind.app.data.model.Purpose
import com.wifind.app.data.model.Transport
import com.wifind.app.device.ConnectionStatus
import com.wifind.app.device.ConnectionTester
import com.wifind.app.device.LocationHelper
import com.wifind.app.device.NetworkMonitor
import com.wifind.app.device.TestResult
import com.wifind.app.ui.state.SharedState
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface SpotsPanel {
    data object Connection : SpotsPanel
    data object Testing : SpotsPanel
    data class Results(val result: TestResult) : SpotsPanel
    data class Spot(val spotId: String) : SpotsPanel
}

class SpotsViewModel(app: Application) : AndroidViewModel(app) {

    private val tester = ConnectionTester(app)
    private val location = LocationHelper(app)
    private var locationJob: Job? = null

    val status: StateFlow<ConnectionStatus> = NetworkMonitor(app).transportFlow()
        .map { tester.status(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), tester.status(Transport.UNKNOWN))

    private val _panel = MutableStateFlow<SpotsPanel>(SpotsPanel.Connection)
    val panel: StateFlow<SpotsPanel> = _panel.asStateFlow()

    private val _filter = MutableStateFlow<Purpose?>(null)
    val filter: StateFlow<Purpose?> = _filter.asStateFlow()

    private val _carrierFilter = MutableStateFlow<Carrier?>(null)
    val carrierFilter: StateFlow<Carrier?> = _carrierFilter.asStateFlow()

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    private val _fullScreen = MutableStateFlow(false)
    val fullScreen: StateFlow<Boolean> = _fullScreen.asStateFlow()

    private val _locationAccuracy = MutableStateFlow<Float?>(null)
    val locationAccuracy: StateFlow<Float?> = _locationAccuracy.asStateFlow()

    /** Last known position (lat, lon), used for "You're 20 m from Cafeteria". */
    private val _here = MutableStateFlow<Pair<Double, Double>?>(null)
    val here: StateFlow<Pair<Double, Double>?> = _here.asStateFlow()

    private val _locationUnavailable = MutableStateFlow(false)
    val locationUnavailable: StateFlow<Boolean> = _locationUnavailable.asStateFlow()

    init {
        // A submitted rating clears the last test, so go back to "Test my connection".
        viewModelScope.launch {
            SharedState.lastTest.collect { test ->
                if (test == null && _panel.value is SpotsPanel.Results) {
                    _panel.value = SpotsPanel.Connection
                }
            }
        }
    }

    fun setFilter(p: Purpose?) { _filter.value = p }
    fun setCarrierFilter(c: Carrier?) { _carrierFilter.value = c }
    fun setQuery(q: String) { _query.value = q }
    fun setFullScreen(full: Boolean) { _fullScreen.value = full }

    /** Shows the cached accuracy right away, then refines it with a fresh fix. */
    fun refreshLocation() {
        if (!location.hasPermission()) {
            _locationAccuracy.value = null
            _locationUnavailable.value = false
            return
        }
        if (locationJob?.isActive == true) return
        locationJob = viewModelScope.launch {
            location.lastKnown()?.takeIf { it.hasAccuracy() }?.let {
                _here.value = it.latitude to it.longitude
                _locationAccuracy.value = it.accuracy
                _locationUnavailable.value = false
            }
            val fresh = location.currentWithAccuracy()?.first?.takeIf { it.hasAccuracy() }
            if (fresh != null) {
                _here.value = fresh.latitude to fresh.longitude
                _locationAccuracy.value = fresh.accuracy
            }
            _locationUnavailable.value = _locationAccuracy.value == null
        }
    }

    fun selectSpot(id: String) {
        if (_panel.value is SpotsPanel.Testing) return
        _panel.value = SpotsPanel.Spot(id)
    }

    fun backToConnection() { _panel.value = SpotsPanel.Connection }

    fun runTest() {
        if (_panel.value is SpotsPanel.Testing) return
        _panel.value = SpotsPanel.Testing
        viewModelScope.launch {
            val result = tester.run()
            SharedState.lastTest.value = result
            _panel.value = SpotsPanel.Results(result)
        }
    }
}