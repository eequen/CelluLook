package com.wifind.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wifind.app.data.model.Purpose
import com.wifind.app.data.model.Spot
import com.wifind.app.device.ConnectionTester
import com.wifind.app.device.ManualNetworkInput
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update

/**
 * Reports flow state (UI_SPEC §5.4–5.6): the chosen spot and the purpose
 * ratings/details travel from the location step to the rate step and are
 * cleared when the flow completes. Scoped to the nested `reports_flow`
 * graph entry in NavGraph, so the state survives step transitions and back
 * navigation but not a finished report.
 *
 * Step 6 adds the speed test and the manual carrier/network-type fallback
 * the rate-step snapshot uses (§7); step 7 adds `submit()`.
 */
class ReportViewModel(
    tester: ConnectionTester,
    manualInput: MutableStateFlow<ManualNetworkInput>,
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

    /** Runs the optional speed test from the rate step (§5.11 flow). */
    fun runSpeedTest() = connection.runSpeedTest(viewModelScope)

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

    /** Clears everything so the next report starts fresh (confirm -> Home). */
    fun reset() {
        _form.value = Form()
        connection.resetSpeed()
    }

    companion object {
        /** "0/200" cap shown under the details field (mockup page 7). */
        const val MAX_DETAILS = 200
    }
}
