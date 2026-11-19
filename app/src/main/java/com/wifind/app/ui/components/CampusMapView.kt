package com.wifind.app.ui.components

import android.Manifest
import android.content.pm.PackageManager
import android.location.Location
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.wifind.app.R
import com.wifind.app.data.local.CampusGeo
import com.wifind.app.data.model.Purpose
import com.wifind.app.data.model.Spot
import com.wifind.app.ui.icons.AppIcons
import com.wifind.app.ui.theme.WiFindDimens
import com.wifind.app.ui.theme.WiFindPalette
import com.wifind.app.ui.theme.WiFindType
import com.wifind.app.util.PinTier
import com.wifind.app.util.Ratings
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.FolderOverlay
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.Polygon
import org.osmdroid.views.overlay.mylocation.GpsMyLocationProvider
import org.osmdroid.views.overlay.mylocation.IMyLocationConsumer
import org.osmdroid.views.overlay.mylocation.IMyLocationProvider

/**
 * Campus map (mockup "WiFind ui ux (1)" pages 3-6): OpenStreetMap tiles
 * under the campus boundary polygon, one three-tier pin per rated spot
 * (green from 4.0, orange 3.0-3.9, red below 3.0; unrated spots draw no
 * pin), the student's position as a navy pin, the dark bottom gradient,
 * the task pill with its dropdown, and locate above the zoom controls.
 *
 * Tiles need a connection; offline the pins and polygon still render over
 * the empty tile grid, so the spot list never disappears (Spec §7).
 */
@Composable
fun CampusMapView(
    campus: CampusGeo,
    spots: List<Spot>,
    filter: Purpose?,
    onFilterChange: (Purpose?) -> Unit,
    onSpotTap: (Spot) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val spotFolder = remember { FolderOverlay() }
    val hasLocationPermission = ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.ACCESS_FINE_LOCATION,
    ) == PackageManager.PERMISSION_GRANTED

    val locationProvider = remember { GpsMyLocationProvider(context) }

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
        }
    }

    // Navy position pin (mockup page 5) — stands in for osmdroid's blue dot
    // so the marker matches the design; hidden until the first fix arrives.
    val userPin = remember(mapView) {
        Marker(mapView).apply {
            setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
            icon = ContextCompat.getDrawable(context, R.drawable.ic_map_pin)
                ?.mutate()
                ?.also { it.setTint(WiFindPalette.ink.toArgb()) }
            setVisible(false)
        }
    }

    val locationConsumer = remember(mapView, userPin) {
        object : IMyLocationConsumer {
            override fun onLocationChanged(location: Location?, provider: IMyLocationProvider?) {
                if (location == null) return
                userPin.position = GeoPoint(location.latitude, location.longitude)
                userPin.setVisible(true)
                mapView.invalidate()
            }
        }
    }

    // Denied permission: no position pin, the rest of the map still works (§7).
    DisposableEffect(hasLocationPermission) {
        val started = hasLocationPermission &&
            locationProvider.startLocationProvider(locationConsumer)
        onDispose {
            if (started) locationProvider.stopLocationProvider()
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
            locationProvider.destroy()
        }
    }

    Box(modifier.clip(RoundedCornerShape(WiFindDimens.cardRadius))) {
        AndroidView(
            factory = { mapView },
            update = { map ->
                spotFolder.items.clear()
                spots.forEach { spot ->
                    val lat = spot.lat ?: return@forEach
                    val lon = spot.lon ?: return@forEach
                    val tint = when (Ratings.pinTier(Ratings.forPurpose(spot, filter))) {
                        PinTier.GREEN -> WiFindPalette.ratingGood
                        PinTier.ORANGE -> WiFindPalette.ratingFair
                        PinTier.RED -> WiFindPalette.pinBad
                        // Unrated for this filter: no pin (§13 assumption).
                        null -> return@forEach
                    }
                    spotFolder.add(
                        Marker(map).apply {
                            position = GeoPoint(lat, lon)
                            setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                            icon = ContextCompat.getDrawable(context, R.drawable.ic_map_pin)
                                ?.mutate()
                                ?.also { it.setTint(tint.toArgb()) }
                            title = spot.name
                            setOnMarkerClickListener { _, _ ->
                                onSpotTap(spot)
                                true
                            }
                        },
                    )
                }
                map.invalidate()
            },
            modifier = Modifier.fillMaxSize(),
        )

        // Dark gradient along the bottom edge (mockup pages 3-6).
        Box(
            Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .height(WiFindDimens.mapGradientHeight)
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Transparent, Color.Black.copy(alpha = 0.55f)),
                    ),
                ),
        )

        // Task pill and its dropdown, bottom-left (mockup pages 3-4).
        MapFilterPill(
            filter = filter,
            onFilterChange = onFilterChange,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 16.dp, bottom = 10.dp),
        )

        // Locate above zoom +/−, bottom-right (mockup pages 4-6).
        Column(
            Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 10.dp, bottom = 10.dp),
        ) {
            MapControl(Icons.Filled.GpsFixed, stringResource(R.string.map_my_location)) {
                locationProvider.lastKnownLocation?.let { fix ->
                    mapView.controller.animateTo(GeoPoint(fix.latitude, fix.longitude))
                }
            }
            Spacer(Modifier.height(6.dp))
            MapControl(Icons.Filled.Add, stringResource(R.string.map_zoom_in)) {
                mapView.controller.zoomIn()
            }
            Spacer(Modifier.height(2.dp))
            MapControl(Icons.Filled.Remove, stringResource(R.string.map_zoom_out)) {
                mapView.controller.zoomOut()
            }
        }
    }
}

/**
 * The map's task pill and dropdown (mockup pages 3-4): rows in the
 * mockup's order with "All" pinned to the bottom row, chevron up because
 * the list grows upward. Rows are 32 dp — the mockup draws them around
 * 12 dp, below a usable tap target (AGENTS_REDESIGN §10).
 */
@Composable
private fun MapFilterPill(
    filter: Purpose?,
    onFilterChange: (Purpose?) -> Unit,
    modifier: Modifier = Modifier,
) {
    var expanded by remember { mutableStateOf(false) }
    val tasks = remember { Purpose.entries.reversed() }
    val shape = RoundedCornerShape(10.dp)

    Column(
        modifier
            .widthIn(min = WiFindDimens.mapPillMinWidth)
            .width(IntrinsicSize.Min)
            .clip(shape)
            .background(WiFindPalette.pill),
    ) {
        if (expanded) {
            tasks.forEachIndexed { index, purpose ->
                if (index > 0) {
                    HorizontalDivider(
                        color = WiFindPalette.panelCardBorder,
                        thickness = WiFindDimens.hairline,
                    )
                }
                PillRow(
                    label = purposeLabel(purpose),
                    onClick = {
                        onFilterChange(purpose)
                        expanded = false
                    },
                )
            }
            HorizontalDivider(
                color = WiFindPalette.panelCardBorder,
                thickness = WiFindDimens.hairline,
            )
        }
        Row(
            Modifier
                .fillMaxWidth()
                .height(32.dp)
                .padding(start = 12.dp)
                .clickable { expanded = !expanded },
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = filter?.let { purposeLabel(it) } ?: stringResource(R.string.filter_all),
                style = WiFindType.chipLabel,
                color = WiFindPalette.ink,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Image(
                painter = AppIcons.chevronUp(),
                contentDescription = null,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

/** One centered row of the map's filter list (mockup page 3). */
@Composable
private fun PillRow(label: String, onClick: () -> Unit) {
    Box(
        Modifier
            .fillMaxWidth()
            .height(32.dp)
            .padding(horizontal = 12.dp)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = WiFindType.chipLabel,
            color = WiFindPalette.ink,
            textAlign = TextAlign.Center,
        )
    }
}

/** Rounded square control floating over the map (mockup pages 4-6). */
@Composable
private fun MapControl(icon: ImageVector, contentDescription: String, onClick: () -> Unit) {
    Box(
        Modifier
            .size(WiFindDimens.mapControlSize)
            .shadow(WiFindDimens.cardShadow, RoundedCornerShape(8.dp))
            .clip(RoundedCornerShape(8.dp))
            .background(WiFindPalette.pill)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = WiFindPalette.ink,
            modifier = Modifier.size(18.dp),
        )
    }
}
