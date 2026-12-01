package com.wifind.app.util

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

object Permissions {
    val REQUIRED = arrayOf(
        Manifest.permission.ACCESS_FINE_LOCATION,
        Manifest.permission.ACCESS_COARSE_LOCATION,
        Manifest.permission.READ_PHONE_STATE
    )

    fun missing(activity: Activity): List<String> =
        REQUIRED.filter {
            ContextCompat.checkSelfPermission(activity, it) != PackageManager.PERMISSION_GRANTED
        }

    fun granted(context: Context, permission: String): Boolean =
        ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED

    fun missing(context: Context): List<String> = REQUIRED.filterNot { granted(context, it) }

    fun mustUseSettings(activity: Activity, missing: List<String>): Boolean =
        missing.none { ActivityCompat.shouldShowRequestPermissionRationale(activity, it) }

    fun openAppSettings(context: Context) {
        context.startActivity(
            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", context.packageName, null))
        )
    }

    fun request(activity: Activity, requestCode: Int = 1001) {
        val m = missing(activity)
        if (m.isNotEmpty()) ActivityCompat.requestPermissions(activity, m.toTypedArray(), requestCode)
    }
}