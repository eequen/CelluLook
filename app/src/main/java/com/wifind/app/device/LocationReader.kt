package com.wifind.app.device

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.LocationManager
import androidx.core.content.ContextCompat
import com.wifind.app.data.model.GeoPos
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * GPS position for spot matching (AGENTS.md, approved 2026-11-18) behind a
 * small wrapper so ViewModels stay testable. Permission is checked on every
 * call: denied location or a missing provider degrades to null ("no
 * suggestion, pick the spot by hand") instead of a crash (Spec §7).
 *
 * The map's blue dot comes from osmdroid's own location overlay; this class
 * only supplies the fix used for matching, so one last-known read per screen
 * is enough — no continuous listener to leak.
 */
class LocationReader(context: Context) {

    private val appContext = context.applicationContext
    private val locationManager =
        appContext.getSystemService(Context.LOCATION_SERVICE) as LocationManager

    /** Best last-known fix, or null (denied, none yet, or every provider failed). */
    suspend fun lastKnown(): GeoPos? = withContext(Dispatchers.IO) {
        if (
            ContextCompat.checkSelfPermission(appContext, Manifest.permission.ACCESS_FINE_LOCATION) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            return@withContext null
        }
        runCatching {
            locationManager.allProviders
                .mapNotNull { provider ->
                    runCatching { locationManager.getLastKnownLocation(provider) }.getOrNull()
                }
                .maxByOrNull { it.time }
                ?.let { GeoPos(lat = it.latitude, lon = it.longitude) }
        }.getOrNull()
    }
}
