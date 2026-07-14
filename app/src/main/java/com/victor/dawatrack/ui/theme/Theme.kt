package com.victor.dawatrack.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Same ledger palette as the DawaTrack web app
val Pine = Color(0xFF0E6B5C)
val PineSoft = Color(0xFFE4F0EC)
val Ink = Color(0xFF14231F)
val Paper = Color(0xFFF7FAF8)
val Line = Color(0xFFD8E4DF)
val Muted = Color(0xFF5E6F69)
val Amber = Color(0xFFB4720F)
val AmberSoft = Color(0xFFFBF1DF)
val Loss = Color(0xFFA93B2A)

private val LightColors = lightColorScheme(
    primary = Pine,
    onPrimary = Color.White,
    primaryContainer = PineSoft,
    onPrimaryContainer = Ink,
    secondary = Amber,
    onSecondary = Color.White,
    secondaryContainer = AmberSoft,
    onSecondaryContainer = Ink,
    error = Loss,
    background = Paper,
    onBackground = Ink,
    surface = Color.White,
    onSurface = Ink,
    surfaceVariant = PineSoft,
    onSurfaceVariant = Muted,
    outline = Line
)

@Composable
fun DawaTrackTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = LightColors, content = content)
}
