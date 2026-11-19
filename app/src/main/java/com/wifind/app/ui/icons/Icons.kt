package com.wifind.app.ui.icons

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.SignalCellularAlt
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.res.painterResource
import com.wifind.app.R

/**
 * Single mapping layer between screens and raw drawables (UI_SPEC §2):
 * screens never reference `R.drawable` directly.
 *
 * Icons the team supplied live in `res/drawable-nodpi/`. Where an asset is
 * missing, the closest Material icon is used and marked `// TODO: replace
 * with team icon`.
 */
object AppIcons {

    // --- Team-provided assets ---

    @Composable
    fun logo(): Painter = painterResource(R.drawable.ic_wifind_logo)

    @Composable
    fun navHome(): Painter = painterResource(R.drawable.ic_nav_home)

    @Composable
    fun navSpots(): Painter = painterResource(R.drawable.ic_nav_spots)

    @Composable
    fun navCompare(): Painter = painterResource(R.drawable.ic_nav_compare)

    @Composable
    fun navReports(): Painter = painterResource(R.drawable.ic_nav_reports)

    @Composable
    fun settings(): Painter = painterResource(R.drawable.ic_settings)

    @Composable
    fun wifi(): Painter = painterResource(R.drawable.ic_wifi)

    @Composable
    fun spotLibrary(): Painter = painterResource(R.drawable.ic_spot_library)

    @Composable
    fun spotLab(): Painter = painterResource(R.drawable.ic_spot_lab)

    @Composable
    fun spotLounge(): Painter = painterResource(R.drawable.ic_spot_lounge)

    @Composable
    fun spotBuilding(): Painter = painterResource(R.drawable.ic_spot_building)

    @Composable
    fun pin(): Painter = painterResource(R.drawable.ic_pin)

    @Composable
    fun clock(): Painter = painterResource(R.drawable.ic_clock)

    @Composable
    fun lightbulb(): Painter = painterResource(R.drawable.ic_lightbulb)

    // --- Material stand-ins for assets the team has not supplied yet ---

    @Composable
    fun checkCircle(): Painter = rememberVectorPainter(Icons.Filled.CheckCircle) // TODO: replace with team icon (ic_check_circle)

    @Composable
    fun search(): Painter = rememberVectorPainter(Icons.Filled.Search) // TODO: replace with team icon (ic_search)

    @Composable
    fun chevronRight(): Painter = rememberVectorPainter(Icons.AutoMirrored.Filled.KeyboardArrowRight) // TODO: replace with team icon (ic_chevron_right)

    @Composable
    fun chevronDown(): Painter = rememberVectorPainter(Icons.Filled.KeyboardArrowDown) // TODO: replace with team icon (ic_chevron_down)

    // Reports flow (UI_SPEC §5.6 rate rows; mockup page 7).

    @Composable
    fun star(): Painter = rememberVectorPainter(Icons.Filled.Star) // TODO: replace with team icon (ic_star)

    @Composable
    fun taskStreaming(): Painter = rememberVectorPainter(Icons.Filled.Videocam) // TODO: replace with team icon

    @Composable
    fun taskOnlineClasses(): Painter = rememberVectorPainter(Icons.Filled.School) // TODO: replace with team icon

    @Composable
    fun taskUpload(): Painter = rememberVectorPainter(Icons.Filled.CloudUpload) // TODO: replace with team icon

    @Composable
    fun taskDownload(): Painter = rememberVectorPainter(Icons.Filled.Download) // TODO: replace with team icon

    @Composable
    fun taskLightBrowsing(): Painter = rememberVectorPainter(Icons.AutoMirrored.Filled.MenuBook) // TODO: replace with team icon

    // Connection card (UI_SPEC §5.1: mobile-data and offline headlines).

    @Composable
    fun cellular(): Painter = rememberVectorPainter(Icons.Filled.SignalCellularAlt) // TODO: replace with team icon

    @Composable
    fun wifiOff(): Painter = rememberVectorPainter(Icons.Filled.WifiOff) // TODO: replace with team icon

    // Shared controls (AGENTS_REDESIGN §4.5).

    @Composable
    fun back(): Painter = rememberVectorPainter(Icons.AutoMirrored.Filled.ArrowBack) // TODO: replace with team icon

    /** Chevron on the map's filter pill (mockup page 4). */
    @Composable
    fun chevronUp(): Painter = rememberVectorPainter(Icons.Filled.KeyboardArrowUp) // TODO: replace with team icon
}
