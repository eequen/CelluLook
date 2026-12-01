package com.wifind.app.ui.screens.spots

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.drawable.Drawable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.wifind.app.R
import com.wifind.app.data.model.Carrier
import com.wifind.app.data.model.Purpose
import com.wifind.app.data.model.Transport
import com.wifind.app.data.repository.SpotSummary
import com.wifind.app.ui.components.ratingColor
import com.wifind.app.ui.theme.WiFindPalette
import com.wifind.app.util.Constants
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.BoundingBox
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.CustomZoomButtonsController
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.Polyline
import org.osmdroid.views.overlay.mylocation.GpsMyLocationProvider
import org.osmdroid.views.overlay.mylocation.MyLocationNewOverlay

class CampusMapController {
    internal var map: MapView? = null
    internal var myLocation: MyLocationNewOverlay? = null

    fun zoomIn() { map?.controller?.zoomIn() }
    fun zoomOut() { map?.controller?.zoomOut() }

    fun locate() {
        val here = myLocation?.myLocation
        val target = here ?: GeoPoint(Constants.CAMPUS_LAT, Constants.CAMPUS_LON)
        map?.controller?.animateTo(target, Constants.CAMPUS_ZOOM + 1, 600L)
    }

    fun focus(lat: Double, lon: Double) {
        map?.controller?.animateTo(GeoPoint(lat, lon), Constants.CAMPUS_ZOOM + 1, 600L)
    }
}

@Composable
fun CampusMap(
    spots: List<SpotSummary>,
    filter: Purpose?,
    carrierFilter: Carrier? = null,
    selectedId: String?,
    controller: CampusMapController,
    onSpotClick: (String) -> Unit,
    modifier: Modifier = Modifier,
    locationAllowed: Boolean = false,
) {
    val context = LocalContext.current
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val currentOnClick = rememberUpdatedState(onSpotClick)

    val mapView = remember {
        MapView(context).apply {
            setTileSource(TileSourceFactory.MAPNIK)
            setMultiTouchControls(true)
            zoomController.setVisibility(CustomZoomButtonsController.Visibility.NEVER)
            minZoomLevel = 14.0
            maxZoomLevel = 20.0
            this.controller.setZoom(Constants.CAMPUS_ZOOM)
            this.controller.setCenter(GeoPoint(Constants.CAMPUS_LAT, Constants.CAMPUS_LON))
            // Once the map has a size, zoom so the campus fills the view (not too far out)
            addOnFirstLayoutListener { _, _, _, _, _ ->
                val lats = Constants.CAMPUS_OUTLINE.map { it.first }
                val lons = Constants.CAMPUS_OUTLINE.map { it.second }
                val box = BoundingBox(lats.maxOrNull()!!, lons.maxOrNull()!!, lats.minOrNull()!!, lons.minOrNull()!!)
                zoomToBoundingBox(box, false, (12 * context.resources.displayMetrics.density).toInt())
            }
            overlays.add(
                Polyline(this).apply {
                    setPoints(Constants.CAMPUS_OUTLINE.map { (lat, lon) -> GeoPoint(lat, lon) })
                    outlinePaint.color = WiFindPalette.navyDark.toArgb()
                    outlinePaint.strokeWidth = 6f
                    // The border is decoration only: without this, tapping it opens
                    // osmdroid's default (empty) info bubble
                    infoWindow = null
                    setOnClickListener { _, _, _ -> false }
                }
            )
        }
    }

    DisposableEffect(lifecycle, mapView) {
        controller.map = mapView
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> mapView.onResume()
                Lifecycle.Event.ON_PAUSE -> mapView.onPause()
                else -> Unit
            }
        }
        lifecycle.addObserver(observer)
        if (lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) mapView.onResume()
        onDispose {
            lifecycle.removeObserver(observer)
            controller.map = null
            mapView.onPause()
            mapView.onDetach()
        }
    }

    // Separate effect so the blue dot also appears when permission is granted later
    DisposableEffect(mapView, locationAllowed) {
        val overlay = if (locationAllowed || hasLocationPermission(context)) {
            MyLocationNewOverlay(GpsMyLocationProvider(context), mapView).apply {
                val dot = locationDot(context)
                setDirectionArrow(dot, dot)
                @Suppress("DEPRECATION")
                setPersonHotspot(dot.width / 2f, dot.height / 2f)
                // Small blue dot only, no large accuracy circle
                setDrawAccuracyEnabled(false)
                enableMyLocation()
            }
        } else {
            null
        }
        if (overlay != null) mapView.overlays.add(overlay)
        controller.myLocation = overlay
        onDispose {
            overlay?.disableMyLocation()
            if (overlay != null) mapView.overlays.remove(overlay)
            controller.myLocation = null
        }
    }

    LaunchedEffect(selectedId) {
        val s = spots.firstOrNull { it.spot.id == selectedId }?.spot ?: return@LaunchedEffect
        val lat = s.lat ?: return@LaunchedEffect
        val lon = s.lon ?: return@LaunchedEffect
        controller.focus(lat, lon)
    }

    AndroidView(
        factory = { mapView },
        modifier = modifier,
        update = { map ->
            map.overlays.removeAll { it is Marker }
            spots.filter { it.spot.hasLocation }.forEach { s ->
                val rating = s.ratingFor(filter)
                if (filter != null && rating == null) return@forEach
                // Wi-Fi tests never count toward carrier stats, so a spot only
                // matches the carrier filter when it has a mobile report on it.
                if (carrierFilter != null &&
                    s.reports.none { r -> r.transport != Transport.WIFI && r.carrier == carrierFilter }
                ) return@forEach
                val color = when {
                    s.spot.id == selectedId -> WiFindPalette.navyDark
                    rating == null -> WiFindPalette.cardBorder
                    else -> ratingColor(rating)
                }
                val marker = Marker(map).apply {
                    position = GeoPoint(s.spot.lat!!, s.spot.lon!!)
                    setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                    icon = pinIcon(context, color.toArgb())
                    title = s.spot.name
                    setOnMarkerClickListener { _, _ ->
                        currentOnClick.value(s.spot.id)
                        true
                    }
                }
                map.overlays.add(marker)
            }
            map.invalidate()
        },
    )
}

private fun pinIcon(context: Context, color: Int): Drawable? =
    ContextCompat.getDrawable(context, R.drawable.ic_map_pin)?.mutate()?.apply { setTint(color) }

private fun locationDot(context: Context): Bitmap {
    val density = context.resources.displayMetrics.density
    val size = (22 * density).toInt()
    val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    val c = size / 2f
    paint.color = android.graphics.Color.argb(60, 0, 0, 0)
    canvas.drawCircle(c, c + density, c - density, paint)
    paint.color = android.graphics.Color.WHITE
    canvas.drawCircle(c, c, c - 2 * density, paint)
    paint.color = android.graphics.Color.rgb(26, 115, 232)
    canvas.drawCircle(c, c, c - 5 * density, paint)
    return bitmap
}

private fun hasLocationPermission(context: Context): Boolean =
    ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) ==
            PackageManager.PERMISSION_GRANTED ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) ==
            PackageManager.PERMISSION_GRANTED