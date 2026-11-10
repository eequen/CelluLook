package com.wifind.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wifind.app.data.model.Carrier
import com.wifind.app.data.model.CarrierMetrics
import com.wifind.app.data.model.ConnectivityReport
import com.wifind.app.data.model.Purpose
import com.wifind.app.data.model.Spot
import com.wifind.app.data.repository.CarrierComparison
import com.wifind.app.data.repository.ReportFeedRepository
import com.wifind.app.data.repository.SpotRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn

/** Screen state for the Compare tab (UI_SPEC §5.3, §7 states). */
sealed interface CompareUiState {
    data object Loading : CompareUiState
    data object Error : CompareUiState

    /**
     * [metrics] is keyed by campus carrier; a carrier without data for the
     * selected spot is absent and its cells show "-". [selectedSpotId] is
     * null until a spot is chosen (the mockup's default state), and
     * [lastTestedEpochMs] / [bestCarrier] are null when there is nothing to
     * report yet (§7: never a fake number).
     */
    data class Success(
        val spots: List<Spot>,
        val selectedSpotId: String?,
        val metrics: Map<Carrier, CarrierMetrics>,
        val lastTestedEpochMs: Long?,
        val bestCarrier: Carrier?,
    ) : CompareUiState
}

/**
 * Compare tab state: spot dropdown selection, purpose chip (§9.6: filters
 * the reports behind the table and "Best-performing Carrier"), and the
 * per-carrier metrics for the selected spot (§5.3).
 */
@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class CompareViewModel(
    private val spotRepository: SpotRepository,
    private val reportFeedRepository: ReportFeedRepository,
) : ViewModel() {

    private val selectedFlow = MutableStateFlow<String?>(null)
    private val purposeFlow = MutableStateFlow<Purpose?>(null)
    private val retryFlow = MutableStateFlow(0)

    val purpose: StateFlow<Purpose?> = purposeFlow

    private val spotsFlow: Flow<Result<List<Spot>>> = retryFlow.flatMapLatest {
        spotRepository.observeSpots()
            .map { Result.success(it) }
            .catch { emit(Result.failure(it)) }
    }

    /**
     * Reports for the selected spot only. An empty list is emitted first so
     * the table clears while a newly selected spot loads — another spot's
     * data must never be shown as if it were current (§7).
     */
    private val reportsFlow: Flow<Result<List<ConnectivityReport>>> =
        retryFlow.flatMapLatest {
            selectedFlow.flatMapLatest { id ->
                if (id == null) {
                    flowOf(Result.success(emptyList()))
                } else {
                    reportFeedRepository.observeReports(id)
                        .map { Result.success(it) }
                        .catch { emit(Result.failure(it)) }
                        .onStart { emit(Result.success(emptyList())) }
                }
            }
        }

    val uiState: StateFlow<CompareUiState> = combine(
        spotsFlow,
        reportsFlow,
        selectedFlow,
        purposeFlow,
    ) { spots, reports, selectedId, purpose ->
        spots.fold(
            onFailure = { CompareUiState.Error },
            onSuccess = { spotList ->
                reports.fold(
                    onFailure = { CompareUiState.Error },
                    onSuccess = { reportList ->
                        val spot = spotList.firstOrNull { it.id == selectedId }
                        val filtered = CarrierComparison.forPurpose(reportList, purpose)
                        CompareUiState.Success(
                            spots = spotList,
                            selectedSpotId = selectedId,
                            metrics = CarrierComparison.metricsByCarrier(filtered),
                            lastTestedEpochMs = spot?.lastTestedEpochMs,
                            bestCarrier = CarrierComparison.bestSpeedCarrier(filtered),
                        )
                    },
                )
            },
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), CompareUiState.Loading)

    fun selectSpot(spotId: String) {
        selectedFlow.value = spotId
    }

    fun setFilter(purpose: Purpose?) {
        purposeFlow.value = purpose
    }

    fun retry() {
        retryFlow.value++
    }
}
