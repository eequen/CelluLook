package com.wifind.app.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.dp

/** Navy vertical gradient for primary buttons and the logo tile (UI_SPEC §3). */
object WiFindGradients {
    val navyVertical = Brush.verticalGradient(
        colors = listOf(WiFindPalette.navy, WiFindPalette.navyDark)
    )
}

/** Shape tokens used by CelluLook screens. */
object WiFindShapes {
    val small = RoundedCornerShape(8.dp)
    val medium = RoundedCornerShape(12.dp)
    val large = RoundedCornerShape(16.dp)
}

private val WiFindM3Shapes = Shapes(
    small = WiFindShapes.small,
    medium = WiFindShapes.medium,
    large = WiFindShapes.large,
)

private val WiFindColorScheme = lightColorScheme(
    primary = WiFindPalette.navy,
    onPrimary = WiFindPalette.onNavy,
    primaryContainer = WiFindPalette.navy,
    onPrimaryContainer = WiFindPalette.onNavy,
    secondary = WiFindPalette.selectedFill,
    onSecondary = WiFindPalette.onNavy,
    secondaryContainer = WiFindPalette.card,
    onSecondaryContainer = WiFindPalette.ink,
    background = WiFindPalette.surface,
    onBackground = WiFindPalette.ink,
    surface = WiFindPalette.surface,
    onSurface = WiFindPalette.ink,
    surfaceVariant = WiFindPalette.card,
    onSurfaceVariant = WiFindPalette.ink,
    outline = WiFindPalette.cardBorder,
    outlineVariant = WiFindPalette.cardBorder,
)

/**
 * App theme: light only for the MVP (UI_SPEC §3). All colors, type, and
 * spacing come from the tokens in this package.
 */
@Composable
fun WiFindTheme(content: @Composable () -> Unit) {
    // Light theme only for the MVP (UI_SPEC §3); dark tokens are not designed yet.
    MaterialTheme(
        colorScheme = WiFindColorScheme,
        typography = WiFindTypography,
        shapes = WiFindM3Shapes,
        content = content,
    )
}
