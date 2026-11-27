package com.example.dsy1105_004v2026.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = DuocRed,
    onPrimary = Color(0xFF3D1220),
    primaryContainer = DuocRedContainer,
    onPrimaryContainer = DuocRedDark,
    secondary = DuocGold,
    onSecondary = Color(0xFF0B3347),
    secondaryContainer = DuocGoldContainer,
    onSecondaryContainer = Color(0xFF0B3347),
    background = SurfaceWarm,
    surface = Color.White,
    surfaceVariant = Color(0xFFF3E8F2),
    error = Color(0xFFB3261E)
)

@Composable
fun DSY1105004V2026Theme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColors,
        typography = Typography,
        content = content
    )
}