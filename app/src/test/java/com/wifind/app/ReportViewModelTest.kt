package com.wifind.app.ui.viewmodel

import com.wifind.app.data.model.Purpose
import com.wifind.app.data.model.Spot
import com.wifind.app.data.model.Transport
import com.wifind.app.data.repository.ReportRepository
import com.wifind.app.data.repository.ReportSubmitter
import com.wifind.app.device.ConnectionTester
import com.wifind.app.device.ManualNetworkInput
import com.wifind.app.device.SpeedResult
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ReportViewModelTest {

    private val manualInput = MutableStateFlow(ManualNetworkInput())

    private val vm = ReportViewModel(
        tester = ConnectionTester(
            currentTransport = { Transport.WIFI },
            test = { SpeedResult(downloadMbps = 24.8, latencyMs = 84) },
        ),
        manualInput = manualInput,
        reportRepository = object : ReportSubmitter {
            override suspend fun submit(
                report: com.wifind.app.data.model.ConnectivityReport,
                isOnline: Boolean,
            ) = ReportRepository.SubmissionResult.Saved
        },
    )

    @Test
    fun initialForm_isEmpty() {
        val form = vm.form.value
        assertNull(form.selectedSpot)
        assertTrue(form.ratings.isEmpty())
        assertEquals("", form.details)
    }

    @Test
    fun speed_startsIdle() {
        assertEquals(SpeedUiState.Idle, vm.speed.value)
    }

    @Test
    fun setManualNetwork_trimsAndStoresBothFields() {
        vm.setManualNetwork("  Globe  ", " LTE ")
        assertEquals(ManualNetworkInput(carrier = "Globe", networkType = "LTE"), manualInput.value)
    }

    @Test
    fun setManualNetwork_blankFieldsClearTheFallback() {
        vm.setManualNetwork("Globe", "LTE")
        vm.setManualNetwork("   ", "")
        assertEquals(ManualNetworkInput(carrier = null, networkType = null), manualInput.value)
    }

    @Test
    fun setRating_storesStarsPerPurpose() {
        vm.setRating(Purpose.STREAMING_MEDIA, 4)
        vm.setRating(Purpose.UPLOADING, 2)
        val form = vm.form.value
        assertEquals(4, form.ratings[Purpose.STREAMING_MEDIA])
        assertEquals(2, form.ratings[Purpose.UPLOADING])
        assertEquals(2, form.ratings.size)
    }

    @Test
    fun setRating_clampsTo1To5() {
        vm.setRating(Purpose.LIGHT_BROWSING, 99)
        assertEquals(5, vm.form.value.ratings[Purpose.LIGHT_BROWSING])
        vm.setRating(Purpose.LIGHT_BROWSING, -3)
        assertEquals(1, vm.form.value.ratings[Purpose.LIGHT_BROWSING])
    }

    @Test
    fun setDetails_truncatesAtMaxDetails() {
        vm.setDetails("x".repeat(ReportViewModel.MAX_DETAILS + 50))
        assertEquals(ReportViewModel.MAX_DETAILS, vm.form.value.details.length)

        vm.setDetails("short note")
        assertEquals("short note", vm.form.value.details)
    }

    @Test
    fun selectSpot_keepsTheChosenSpot() {
        val spot = Spot(id = "library", name = "Library")
        vm.selectSpot(spot)
        assertEquals(spot, vm.form.value.selectedSpot)

        vm.selectSpot(null)
        assertNull(vm.form.value.selectedSpot)
    }

    @Test
    fun reset_clearsEverything() {
        vm.selectSpot(Spot(id = "library", name = "Library"))
        vm.setRating(Purpose.STREAMING_MEDIA, 5)
        vm.setDetails("notes")
        vm.reset()
        val form = vm.form.value
        assertNull(form.selectedSpot)
        assertTrue(form.ratings.isEmpty())
        assertEquals("", form.details)
    }
}
