package com.wifind.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/** Day 3: holds auto-read snapshot + ratings + speed result for the form. */
class ReportViewModel : ViewModel() {
    data class UiState(
        val ssid: String? = null,
        val bssid: String? = null,
        val rssi: Int? = null,
        val carrier: String = "Unknown",
        val downloadMbps: Double? = null,
        val latencyMs: Long? = null,
        val ratingVideo: Int = 0,
        val ratingUpload: Int = 0,
        val ratingDownload: Int = 0,
        val ratingReading: Int = 0,
        val submitting: Boolean = false,
        val queuedOffline: Boolean = false
    )

    private val _ui = MutableStateFlow(UiState())
    val ui: StateFlow<UiState> = _ui
}
