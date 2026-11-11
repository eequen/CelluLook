package com.wifind.app.ui.viewmodel

import com.wifind.app.device.SpeedResult
import com.wifind.app.device.SpeedTestOutcome

/**
 * Speed-test state shown by the Home results sheet (UI_SPEC §9.2) and the
 * rate-step snapshot (step 6). Idle also covers a reset report flow.
 */
sealed interface SpeedUiState {
    /** No test run yet. */
    data object Idle : SpeedUiState

    /** Test in flight. */
    data object Running : SpeedUiState

    /** Finished; individual metrics may still be null and render as "-". */
    data class Done(val result: SpeedResult) : SpeedUiState

    /** Device reports no connection — distinct copy from a failed test (§7). */
    data object NoConnection : SpeedUiState

    /** Connected, but the test could not complete (§7: message + retry). */
    data object Error : SpeedUiState
}

/** Maps the tester's outcome onto the UI state (pure, unit-tested). */
fun SpeedTestOutcome.toUiState(): SpeedUiState = when (this) {
    is SpeedTestOutcome.Success -> SpeedUiState.Done(result)
    SpeedTestOutcome.NoConnection -> SpeedUiState.NoConnection
    SpeedTestOutcome.Failed -> SpeedUiState.Error
}
