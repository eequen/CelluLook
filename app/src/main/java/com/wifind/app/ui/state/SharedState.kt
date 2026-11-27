package com.wifind.app.ui.state

import com.wifind.app.device.TestResult
import kotlinx.coroutines.flow.MutableStateFlow

object SharedState {
    val lastTest = MutableStateFlow<TestResult?>(null)
    val spotsFocusId = MutableStateFlow<String?>(null)
    val compareSpotId = MutableStateFlow<String?>(null)
}