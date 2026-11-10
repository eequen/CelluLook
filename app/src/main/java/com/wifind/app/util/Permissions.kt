package com.wifind.app.util

import android.Manifest
import android.app.Activity
import android.content.pm.PackageManager
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

/** Day 2: runtime permission helper for location + phone state. */
object Permissions {
    val REQUIRED = arrayOf(
        Manifest.permission.ACCESS_FINE_LOCATION,
        // Requested together with FINE (required on Android 12+)
        Manifest.permission.ACCESS_COARSE_LOCATION,
        Manifest.permission.READ_PHONE_STATE
    )

    fun missing(activity: Activity): List<String> =
        REQUIRED.filter {
            ContextCompat.checkSelfPermission(activity, it) != PackageManager.PERMISSION_GRANTED
        }

    fun request(activity: Activity, requestCode: Int = 1001) {
        val m = missing(activity)
        if (m.isNotEmpty()) ActivityCompat.requestPermissions(activity, m.toTypedArray(), requestCode)
    }
}
