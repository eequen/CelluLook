package com.wifind.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wifind.app.data.model.Purpose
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
 * Spots tab state: repository-backed list, purpose chip (single-select,
 * "All" default) and search query (UI_SPEC §5.2).
 */
@OptIn(ExperimentalCoroutinesApi::class)
class SpotsViewModel(
    private val repository: SpotRepository,
) : ViewModel() {

    private val queryFlow = MutableStateFlow("")
    private val filterFlow = MutableStateFlow<Purpose?>(null)
    private val retryFlow = MutableStateFlow(0)

    val query: StateFlow<String> = queryFlow
    val filter: StateFlow<Purpose?> = filterFlow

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

    /** Search hits name and detail line; the chip picks the rating and sort (§5.2, §8). */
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
