package com.wifind.app.ui.icons

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.CompareArrows
import androidx.compose.material.icons.filled.Person
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.res.painterResource
import com.wifind.app.R

object AppIcons {

    @Composable
    fun logo(): Painter = painterResource(R.drawable.cellulook_logo)

    @Composable
    fun navHome(): Painter = painterResource(R.drawable.ic_nav_home)

    @Composable
    fun navSpots(): Painter = painterResource(R.drawable.ic_nav_spots)

    @Composable
    fun navCompare(): Painter = painterResource(R.drawable.ic_nav_compare)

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

    @Composable
    fun homeBanner(): Painter = painterResource(R.drawable.home_banner)

    @Composable
    fun checkCircle(): Painter = rememberVectorPainter(Icons.Filled.CheckCircle)

    @Composable
    fun search(): Painter = rememberVectorPainter(Icons.Filled.Search)

    @Composable
    fun chevronRight(): Painter = rememberVectorPainter(Icons.AutoMirrored.Filled.KeyboardArrowRight)

    @Composable
    fun chevronDown(): Painter = rememberVectorPainter(Icons.Filled.KeyboardArrowDown)

    // New bottom nav icons for CelluLook
    @Composable
    fun home(): Painter = rememberVectorPainter(Icons.Filled.Home)

    @Composable
    fun mapPin(): Painter = rememberVectorPainter(Icons.Filled.LocationOn)

    @Composable
    fun compare(): Painter = rememberVectorPainter(Icons.Filled.CompareArrows)

    @Composable
    fun profile(): Painter = rememberVectorPainter(Icons.Filled.Person)
}