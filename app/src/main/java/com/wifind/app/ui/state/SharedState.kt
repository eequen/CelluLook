package com.wifind.app.ui.state

import com.wifind.app.data.model.Carrier
import com.wifind.app.device.TestResult
import kotlinx.coroutines.flow.MutableStateFlow

object SharedState {
    val lastTest = MutableStateFlow<TestResult?>(null)
    val spotsFocusId = MutableStateFlow<String?>(null)
    val compareSpotId = MutableStateFlow<String?>(null)
    /** Carrier chosen on Home, also used by View All. Null means all carriers. */
    val homeCarrierFilter = MutableStateFlow<Carrier?>(null)
}