package com.wifind.app.ui.icons

import androidx.compose.material.icons.Icons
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
    fun homeBanner(): Painter = painterResource(R.drawable.home_banner)

    @Composable
    fun search(): Painter = rememberVectorPainter(Icons.Filled.Search)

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