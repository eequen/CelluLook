package com.wifind.app.ui.viewmodel

import com.wifind.app.device.ConnectionTester
import com.wifind.app.device.ManualNetworkInput
import com.wifind.app.util.ConnectionFormat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

/**
 * Speed-test + manual-input state shared by HomeViewModel and
 * ReportViewModel (step 6): one copy of the state machine so the Home sheet
 * and the rate-step snapshot cannot drift apart. The launching scope comes
 * from the owning ViewModel, so the test dies with the screen that started it.
 */
class ConnectionInputState(
    private val tester: ConnectionTester,
    private val manualInput: MutableStateFlow<ManualNetworkInput>,
) {
    /** Manual carrier/network-type entry (UI_SPEC §7), shared app-wide. */
    val manual: StateFlow<ManualNetworkInput> = manualInput

    private val _speed = MutableStateFlow<SpeedUiState>(SpeedUiState.Idle)

    /** Connection-test state (UI_SPEC §9.2 results, rate-step test). */
    val speed: StateFlow<SpeedUiState> = _speed

    /**
     * Runs the speed test; guarded against double taps. Offline is reported
     * as its own state by [ConnectionTester] (§7), never as a crash.
     */
    fun runSpeedTest(scope: CoroutineScope) {
        if (_speed.value is SpeedUiState.Running) return
        _speed.value = SpeedUiState.Running
        scope.launch {
            _speed.value = tester.run().toUiState()
        }
    }

    /** Saves the manual carrier/network-type fallback (§7), trimmed. */
    fun setManualNetwork(carrier: String?, networkType: String?) {
        manualInput.value = ManualNetworkInput(
            carrier = ConnectionFormat.manualText(carrier),
            networkType = ConnectionFormat.manualText(networkType),
        )
    }

    /**
     * Seeds a result produced by another screen (the Spots results panel,
     * AGENTS_REDESIGN §9.3) so the rate step shows that run instead of
     * asking for a second test. Never overwrites a test that is running.
     */
    fun seedSpeed(state: SpeedUiState) {
        if (_speed.value is SpeedUiState.Running) return
        _speed.value = state
    }

    /** Back to Idle when a report flow finishes (confirm -> Home). */
    fun resetSpeed() {
        _speed.value = SpeedUiState.Idle
    }
}
