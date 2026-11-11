package com.wifind.app.device

import com.wifind.app.data.model.Transport
import com.wifind.app.ui.viewmodel.SpeedUiState
import com.wifind.app.ui.viewmodel.toUiState
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

class ConnectionTesterTest {

    private val sample = SpeedResult(downloadMbps = 24.8, latencyMs = 84)

    @Test
    fun offline_reportsNoConnectionWithoutRunningTheTest() = runBlocking {
        val tester = ConnectionTester(
            currentTransport = { Transport.OFFLINE },
            test = { throw AssertionError("test must not run while offline") },
        )
        assertEquals(SpeedTestOutcome.NoConnection, tester.run())
    }

    @Test
    fun connected_runsTheTestAndReturnsItsResult() = runBlocking {
        val tester = ConnectionTester(currentTransport = { Transport.WIFI }, test = { sample })
        assertEquals(SpeedTestOutcome.Success(sample), tester.run())
    }

    @Test
    fun partialResult_isStillSuccess() = runBlocking {
        val latencyOnly = SpeedResult(downloadMbps = null, latencyMs = 84)
        val tester = ConnectionTester(
            currentTransport = { Transport.CELLULAR },
            test = { latencyOnly },
        )
        assertEquals(SpeedTestOutcome.Success(latencyOnly), tester.run())
    }

    @Test
    fun allNullMetrics_isFailed() = runBlocking {
        val tester = ConnectionTester(
            currentTransport = { Transport.WIFI },
            test = { SpeedResult(downloadMbps = null, latencyMs = null) },
        )
        assertEquals(SpeedTestOutcome.Failed, tester.run())
    }

    @Test
    fun runnerException_isFailed() = runBlocking {
        val tester = ConnectionTester(
            currentTransport = { Transport.WIFI },
            test = { error("boom") },
        )
        assertEquals(SpeedTestOutcome.Failed, tester.run())
    }

    @Test
    fun transportReaderFailure_fallsBackToRunningTheTest() = runBlocking {
        val tester = ConnectionTester(
            currentTransport = { throw IllegalStateException("no permission") },
            test = { sample },
        )
        assertEquals(SpeedTestOutcome.Success(sample), tester.run())
    }

    @Test
    fun outcomes_mapToUiStates() {
        assertEquals(SpeedUiState.NoConnection, SpeedTestOutcome.NoConnection.toUiState())
        assertEquals(SpeedUiState.Error, SpeedTestOutcome.Failed.toUiState())
        assertEquals(SpeedUiState.Done(sample), SpeedTestOutcome.Success(sample).toUiState())
    }
}
