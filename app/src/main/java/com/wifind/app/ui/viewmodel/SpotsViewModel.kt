package com.wifind.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import com.wifind.app.data.model.Purpose
import com.wifind.app.data.model.Spot
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/** Day 4: Firestore-backed spots list, purpose filter, most-recent-first. */
class SpotsViewModel : ViewModel() {
    private val _filter = MutableStateFlow<Purpose?>(null)
    val filter: StateFlow<Purpose?> = _filter

    private val _spots = MutableStateFlow<List<Spot>>(emptyList())
    val spots: StateFlow<List<Spot>> = _spots

    fun setFilter(purpose: Purpose?) { _filter.value = purpose }
}
