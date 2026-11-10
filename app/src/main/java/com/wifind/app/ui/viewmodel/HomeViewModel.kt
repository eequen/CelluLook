package com.wifind.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wifind.app.data.model.Spot
import com.wifind.app.data.repository.SpotRepository
import com.wifind.app.util.Ratings
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

/** Screen state for the Home tab (UI_SPEC §5.1, §7 states). */
sealed interface HomeUiState {
    data object Loading : HomeUiState
    data object Error : HomeUiState

    /**
     * [recommended] = top-rated spots with data, newest first (§5.1).
     * [selectedSpotId] is the dropdown choice used by "Test my connection"
     * once step 6 wires it (§9.3 default).
     */
    data class Success(
        val spots: List<Spot>,
        val recommended: List<Spot>,
        val selectedSpotId: String?,
    ) : HomeUiState
}

/** Home tab state: repository-backed spot list plus the selected location. */
@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModel(
    private val repository: SpotRepository,
) : ViewModel() {

    private val selectedIdFlow = MutableStateFlow<String?>(null)
    private val retryFlow = MutableStateFlow(0)

    val uiState: StateFlow<HomeUiState> = combine(
        retryFlow.flatMapLatest {
            repository.observeSpots()
                .map { Result.success(it) }
                .catch { emit(Result.failure(it)) }
        },
        selectedIdFlow,
    ) { loaded, selectedId ->
        loaded.fold(
            onSuccess = { HomeUiState.Success(it, Ratings.topRated(it, 3), selectedId) },
            onFailure = { HomeUiState.Error },
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeUiState.Loading)

    fun selectSpot(spotId: String) {
        selectedIdFlow.value = spotId
    }

    fun retry() {
        retryFlow.value++
    }
}
