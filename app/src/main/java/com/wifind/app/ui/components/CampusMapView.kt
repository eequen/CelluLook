package com.wifind.app.ui.components

import android.Manifest
import android.content.pm.PackageManager
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.wifind.app.R
import com.wifind.app.data.local.CampusGeo
import com.wifind.app.data.model.Spot
import com.wifind.app.ui.theme.WiFindPalette
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.FolderOverlay
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.Polygon
import org.osmdroid.views.overlay.mylocation.GpsMyLocationProvider
import org.osmdroid.views.overlay.mylocation.MyLocationNewOverlay

/**
 * Campus map (step 8; mockup "WiFind ui ux (1)" pages 3–6): OpenStreetMap
 * tiles under the campus boundary polygon, one pin per spot, and the blue
 * dot for the student's position when location permission is granted. Zoom
 * and re-center buttons float on the right edge like the mockup.
 *
 * Tiles need a connection; offline the pins and polygon still render over
 * the empty tile grid, so the spot list never disappears (Spec §7).
 */
@Composable
fun CampusMapView(
    campus: CampusGeo,
    spots: List<Spot>,
    onSpotTap: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val spotFolder = remember { FolderOverlay() }
    var myLocationOverlay by remember { mutableStateOf<MyLocationNewOverlay?>(null) }

    val mapView = remember {
        MapView(context).apply {
            setTileSource(TileSourceFactory.MAPNIK)
            setMultiTouchControls(true)
            // One campus: no infinite panning past its edges.
            isHorizontalMapRepetitionEnabled = false
            isVerticalMapRepetitionEnabled = false
            controller.setZoom(17.5)
            controller.setCenter(GeoPoint(campus.center.lat, campus.center.lon))
            overlays += Polygon(this).apply {
                points = campus.polygon.map { GeoPoint(it.lat, it.lon) }
                fillPaint.color = WiFindPalette.navy.copy(alpha = 0.08f).toArgb()
                outlinePaint.color = WiFindPalette.navy.toArgb()
                outlinePaint.strokeWidth = 6f
            }
            overlays += spotFolder
            val locationOverlay = MyLocationNewOverlay(GpsMyLocationProvider(context), this)
            if (
                ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) ==
                PackageManager.PERMISSION_GRANTED
            ) {
                // Denied permission: no blue dot, the rest of the map still works (§7).
                locationOverlay.enableMyLocation()
            }
            overlays += locationOverlay
            myLocationOverlay = locationOverlay
        }
    }

    // osmdroid drives its own refresh loop; bridge it to the Compose lifecycle.
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> mapView.onResume()
                Lifecycle.Event.ON_PAUSE -> mapView.onPause()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            mapView.onPause()
        }
    }

    Box(modifier) {
        AndroidView(
            factory = { mapView },
            update = { map ->
                spotFolder.items.clear()
                spots.forEach { spot ->
                    val lat = spot.lat ?: return@forEach
                    val lon = spot.lon ?: return@forEach
                    spotFolder.add(
                        Marker(map).apply {
                            position = GeoPoint(lat, lon)
                            setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                            icon = ContextCompat.getDrawable(context, R.drawable.ic_map_pin)
                            title = spot.name
                            setOnMarkerClickListener { _, _ ->
                                onSpotTap(spot.id)
                                true
                            }
                        },
                    )
                }
                map.invalidate()
            },
            modifier = Modifier.fillMaxSize(),
        )

        Column(Modifier.align(Alignment.CenterEnd).padding(end = 8.dp)) {
            MapIconButton(Icons.Filled.Add, stringResource(R.string.map_zoom_in)) {
                mapView.controller.zoomIn()
            }
            MapIconButton(Icons.Filled.Remove, stringResource(R.string.map_zoom_out)) {
                mapView.controller.zoomOut()
            }
            Spacer(Modifier.height(8.dp))
            MapIconButton(Icons.Filled.MyLocation, stringResource(R.string.map_my_location)) {
                myLocationOverlay?.myLocation?.let { fix -> mapView.controller.animateTo(fix) }
            }
        }
    }
}

/** White circular control floating over the map (mockup right-edge buttons). */
@Composable
private fun MapIconButton(icon: ImageVector, contentDescription: String, onClick: () -> Unit) {
    Surface(shape = CircleShape, color = WiFindPalette.surface, shadowElevation = 4.dp) {
        IconButton(onClick = onClick) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = WiFindPalette.navy,
            )
        }
    }
}
