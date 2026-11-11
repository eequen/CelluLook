package com.wifind.app.device

import com.wifind.app.data.model.Transport
import kotlinx.coroutines.CancellationException

/** Result of one speed-test attempt (UI_SPEC §7 error states, §9.2). */
sealed interface SpeedTestOutcome {
    /** At least one metric came back — the UI shows what it got ("-" for the rest). */
    data class Success(val result: SpeedResult) : SpeedTestOutcome

    /** The device reports no connection: distinct copy from a failed test (§7). */
    data object NoConnection : SpeedTestOutcome

    /** Connected, but the test could not complete (HTTP error, timeout, ...). */
    data object Failed : SpeedTestOutcome
}

/**
 * Runs the speed test with the pre-checks the UI needs: offline is its own
 * outcome (never a crash), and the runner's null metrics (it swallows its
 * own errors) map to [SpeedTestOutcome.Failed]. The device-facing pieces are
 * injected as lambdas so this logic is unit-testable without Android.
 */
class ConnectionTester(
    private val currentTransport: () -> Transport,
    private val test: suspend () -> SpeedResult,
) {
    suspend fun run(): SpeedTestOutcome {
        val transport = try {
            currentTransport()
        } catch (_: Exception) {
            Transport.UNKNOWN
        }
        if (transport == Transport.OFFLINE) return SpeedTestOutcome.NoConnection

        val result = try {
            test()
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            return SpeedTestOutcome.Failed
        }
        // Both metrics null = nothing usable came back (runner reports failures that way).
        return if (result.downloadMbps == null && result.latencyMs == null) {
            SpeedTestOutcome.Failed
        } else {
            SpeedTestOutcome.Success(result)
        }
    }
}
