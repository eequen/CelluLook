package com.wifind.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.wifind.app.ui.navigation.WiFindNavGraph
import com.wifind.app.ui.theme.WiFindTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            WiFindTheme {
                WiFindNavGraph()
            }
        }
    }
}
