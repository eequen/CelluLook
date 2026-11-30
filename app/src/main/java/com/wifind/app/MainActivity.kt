package com.wifind.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.LaunchedEffect
import com.wifind.app.ui.navigation.WiFindNavGraph
import com.wifind.app.ui.theme.WiFindTheme
import com.wifind.app.util.Permissions

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        // Leave the splash theme (set in the manifest) before the first screen is drawn
        setTheme(R.style.Theme_WiFind_Main)
        super.onCreate(savedInstanceState)
        setContent {
            WiFindTheme {
                val launcher = rememberLauncherForActivityResult(
                    ActivityResultContracts.RequestMultiplePermissions()
                ) { }
                LaunchedEffect(Unit) {
                    val missing = Permissions.missing(this@MainActivity)
                    if (missing.isNotEmpty()) launcher.launch(missing.toTypedArray())
                }
                WiFindNavGraph()
            }
        }
    }
}