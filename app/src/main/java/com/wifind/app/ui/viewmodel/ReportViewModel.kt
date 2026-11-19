package com.wifind.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wifind.app.data.model.ConnectivityReport
import com.wifind.app.data.model.NetworkGen
import com.wifind.app.data.model.Purpose
import com.wifind.app.data.model.Spot
import com.wifind.app.data.model.Transport
import com.wifind.app.data.repository.ReportRepository
import com.wifind.app.data.repository.ReportSubmitter
import com.wifind.app.device.DeviceDetails
import com.wifind.app.device.ConnectionTester
import com.wifind.app.device.ManualNetworkInput
import com.wifind.app.device.SpeedResult
import com.wifind.app.util.CarrierMatch
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Reports flow state (UI_SPEC §5.4–5.6): the chosen spot and the purpose
 * ratings/details travel from the location step to the rate step and are
 * cleared when the flow completes. Scoped to the nested `reports_flow`
 * graph entry in NavGraph, so the state survives step transitions and back
 * navigation but not a finished report.
 *
 * Owns the form and submits the report from the rate step.
 */
class ReportViewModel(
    tester: ConnectionTester,
    manualInput: MutableStateFlow<ManualNetworkInput>,
    private val reportRepository: ReportSubmitter,
) : ViewModel() {

    /** Everything the flow collects before a report can be built. */
    data class Form(
        val selectedSpot: Spot? = null,
        /** purpose -> stars (1..5); a missing entry means "not rated yet". */
        val ratings: Map<Purpose, Int> = emptyMap(),
        /** Optional notes, capped at [MAX_DETAILS] characters (mockup page 7). */
        val details: String = "",
    )

    private val _form = MutableStateFlow(Form())
    val form: StateFlow<Form> = _form

    /** Speed test + manual carrier/network-type fallback (§7). */
    private val connection = ConnectionInputState(tester, manualInput)
    val speed: StateFlow<SpeedUiState> get() = connection.speed
    val manual: StateFlow<ManualNetworkInput> get() = connection.manual

    private val _submission = MutableStateFlow<ReportSubmissionState>(ReportSubmissionState.Idle)
    val submission: StateFlow<ReportSubmissionState> = _submission.asStateFlow()

    /** Runs the optional speed test from the rate step (§5.11 flow). */
    fun runSpeedTest() = connection.runSpeedTest(viewModelScope)

    /**
     * Seeds a run the Spots results panel already finished (mockup page 6 ->
     * 7) so the rate step shows that run instead of testing twice. A run in
     * progress is never overwritten (§8: real data only).
     */
    fun seedSpeed(result: SpeedResult) = connection.seedSpeed(SpeedUiState.Done(result))

    /** Saves the manual carrier/network-type fallback (§7). */
    fun setManualNetwork(carrier: String?, networkType: String?) =
        connection.setManualNetwork(carrier, networkType)

    fun selectSpot(spot: Spot?) {
        _form.update { it.copy(selectedSpot = spot) }
    }

    /** Stores [stars] for [purpose], clamped to 1..5 (0 is never stored). */
    fun setRating(purpose: Purpose, stars: Int) {
        _form.update { form ->
            form.copy(ratings = form.ratings + (purpose to stars.coerceIn(1, 5)))
        }
    }

    /** Notes text, truncated to the field's counter limit. */
    fun setDetails(text: String) {
        _form.update { it.copy(details = text.take(MAX_DETAILS)) }
    }

    fun submit(details: DeviceDetails?, transport: Transport, speed: SpeedUiState) {
        if (_submission.value == ReportSubmissionState.Submitting) return
        val current = _form.value
        val spot = current.selectedSpot
        if (spot == null) {
            _submission.value = ReportSubmissionState.Error("Select a campus location before submitting.")
            return
        }

        val networkInput = connection.manual.value
        val cellular = details?.cellular
        val speedResult = (speed as? SpeedUiState.Done)?.result
        val carrier = CarrierMatch.forReport(transport, cellular, networkInput.carrier)
        val networkGen = when {
            transport == Transport.WIFI -> NetworkGen.WIFI
            cellular?.networkGen != null && cellular.networkGen != NetworkGen.UNKNOWN -> cellular.networkGen
            else -> networkInput.networkType.toNetworkGen()
        }
        val report = ConnectivityReport(
            spotId = spot.id,
            wifiSsid = details?.wifi?.ssid,
            wifiBssid = details?.wifi?.bssid,
            wifiRssiDbm = details?.wifi?.rssiDbm,
            carrier = carrier,
            networkGen = networkGen,
            cellDbm = cellular?.dbm,
            transport = transport,
            downloadMbps = speedResult?.downloadMbps,
            latencyMs = speedResult?.latencyMs,
            ratingStreaming = current.ratings[Purpose.STREAMING_MEDIA] ?: 0,
            ratingOnlineClasses = current.ratings[Purpose.ONLINE_CLASSES] ?: 0,
            ratingUpload = current.ratings[Purpose.UPLOADING] ?: 0,
            ratingDownload = current.ratings[Purpose.DOWNLOADING] ?: 0,
            ratingBrowsing = current.ratings[Purpose.LIGHT_BROWSING] ?: 0,
            comment = current.details,
        )

        viewModelScope.launch {
            _submission.value = ReportSubmissionState.Submitting
            try {
                val result = reportRepository.submit(
                    report = report,
                    isOnline = transport != Transport.OFFLINE,
                )
                _submission.value = when (result) {
                    ReportRepository.SubmissionResult.Saved -> ReportSubmissionState.Saved
                    ReportRepository.SubmissionResult.Queued -> ReportSubmissionState.Queued
                }
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                _submission.value = ReportSubmissionState.Error(
                    exception.message ?: "Couldn't submit your report. Please try again.",
                )
            }
        }
    }

    /** Clears everything so the next report starts fresh (confirm -> Home). */
    fun reset() {
        _form.value = Form()
        _submission.value = ReportSubmissionState.Idle
        connection.resetSpeed()
    }

    private fun String?.toNetworkGen(): NetworkGen = when (this?.trim()?.lowercase()) {
        "2g", "gsm", "edge" -> NetworkGen.G2
        "3g", "h+", "hspa" -> NetworkGen.G3
        "4g", "lte" -> NetworkGen.G4
        "5g", "nr" -> NetworkGen.G5
        else -> NetworkGen.UNKNOWN
    }

    companion object {
        /** "0/200" cap shown under the details field (mockup page 7). */
        const val MAX_DETAILS = 200
    }

    sealed interface ReportSubmissionState {
        data object Idle : ReportSubmissionState
        data object Submitting : ReportSubmissionState
        data object Saved : ReportSubmissionState
        data object Queued : ReportSubmissionState
        data class Error(val message: String) : ReportSubmissionState
    }
}
