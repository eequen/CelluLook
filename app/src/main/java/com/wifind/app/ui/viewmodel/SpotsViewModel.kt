package com.wifind.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wifind.app.data.model.ConnectivityReport
import com.wifind.app.data.model.Purpose
import com.wifind.app.data.model.Spot
import com.wifind.app.data.repository.ReportFeedRepository
import com.wifind.app.data.repository.SpotRepository
import com.wifind.app.device.ConnectionTester
import com.wifind.app.device.ManualNetworkInput
import com.wifind.app.util.Ratings
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

/** Screen state for the Spots tab (UI_SPEC §7 states). */
sealed interface SpotsUiState {
    data object Loading : SpotsUiState
    data object Error : SpotsUiState

    /** [spots] is filtered by [query] and ranked by [filter], ready to render. */
    data class Success(
        val spots: List<Spot>,
        val query: String,
        val filter: Purpose?,
    ) : SpotsUiState
}

/**
 * Spots tab state (UI_SPEC §5.2 + AGENTS_REDESIGN §4.7): repository-backed
 * spots, the map's purpose filter ("All" default), search, the selected
 * spot whose detail card sits under the map, its reports for the detail
 * metrics, and the connection test that fills the results panel. No signal
 * values are produced here — they only ever come from real reports (§8).
 */
@OptIn(ExperimentalCoroutinesApi::class)
class SpotsViewModel(
    private val repository: SpotRepository,
    reportFeedRepository: ReportFeedRepository,
    tester: ConnectionTester,
    manualInput: MutableStateFlow<ManualNetworkInput>,
) : ViewModel() {

    private val queryFlow = MutableStateFlow("")
    private val filterFlow = MutableStateFlow<Purpose?>(null)
    private val retryFlow = MutableStateFlow(0)

    /** Spot whose detail card is open under the map; null shows the default panel. */
    private val selectedFlow = MutableStateFlow<Spot?>(null)

    val query: StateFlow<String> = queryFlow
    val filter: StateFlow<Purpose?> = filterFlow
    val selectedSpot: StateFlow<Spot?> = selectedFlow

    /** Speed test + manual carrier/network-type fallback (§7), same state machine as Home. */
    private val connection = ConnectionInputState(tester, manualInput)
    val speed: StateFlow<SpeedUiState> get() = connection.speed
    val manual: StateFlow<ManualNetworkInput> get() = connection.manual

    /** Reports of the selected spot, live, for the detail card's metric rows. */
    val detailReports: StateFlow<List<ConnectivityReport>> = selectedFlow
        .flatMapLatest { spot ->
            spot?.let { reportFeedRepository.observeReports(it.id) } ?: flowOf(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val uiState: StateFlow<SpotsUiState> = combine(
        retryFlow.flatMapLatest {
            repository.observeSpots()
                .map { Result.success(it) }
                .catch { emit(Result.failure(it)) }
        },
        queryFlow,
        filterFlow,
    ) { loaded, query, filter ->
        loaded.fold(
            onSuccess = { SpotsUiState.Success(visible(it, query, filter), query, filter) },
            onFailure = { SpotsUiState.Error },
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SpotsUiState.Loading)

    fun setQuery(value: String) {
        queryFlow.value = value
    }

    fun setFilter(purpose: Purpose?) {
        filterFlow.value = purpose
    }

    fun retry() {
        retryFlow.value++
    }

    /** Opens the detail card for [spot] (map pin tap or Home's recommended cards). */
    fun selectSpot(spot: Spot?) {
        selectedFlow.value = spot
    }

    /** Detail card's back button / system back: back to the previous panel. */
    fun clearSelection() {
        selectedFlow.value = null
    }

    /** Runs the panel's speed test; guarded against double taps (§9.2). */
    fun runSpeedTest() = connection.runSpeedTest(viewModelScope)

    /** Results panel's back button: close results, default panel again. */
    fun resetSpeed() = connection.resetSpeed()

    /** Saves the manual carrier/network-type fallback (§7). */
    fun setManualNetwork(carrier: String?, networkType: String?) =
        connection.setManualNetwork(carrier, networkType)

    /**
     * "Add Location" (mockup page 6): hand the test result to the report
     * flow, then drop the panel back to its default state.
     */
    fun resetPanel() {
        selectedFlow.value = null
        connection.resetSpeed()
    }

    /** Search hits name and detail line; the filter picks the rating and sort (§5.2, §8). */
    private fun visible(spots: List<Spot>, query: String, purpose: Purpose?): List<Spot> {
        val q = query.trim()
        return spots
            .filter { q.isEmpty() || it.name.contains(q, true) || it.detailLine().contains(q, true) }
            .sortedWith(
                compareByDescending<Spot> { Ratings.forPurpose(it, purpose) ?: Double.NEGATIVE_INFINITY }
                    .thenByDescending { it.lastTestedEpochMs },
            )
    }
}
