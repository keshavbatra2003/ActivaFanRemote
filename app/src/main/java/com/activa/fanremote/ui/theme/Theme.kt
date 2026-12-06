package com.activa.fanremote.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

object RemoteColors {
    val Background = Color(0xFF0B0E14)
    val Surface = Color(0xFF151A24)
    val SurfaceElevated = Color(0xFF1E2534)
    val Border = Color(0xFF2A3346)
    val TextPrimary = Color(0xFFF8FAFC)
    val TextSecondary = Color(0xFF94A3B8)

    val PowerOn = Color(0xFF22C55E)
    val PowerOff = Color(0xFFEF4444)
    val BoostOrange = Color(0xFFF97316)
    val AccentCyan = Color(0xFF38BDF8)
    val WarningAmber = Color(0xFFF59E0B)
    val WarningContainer = Color(0xFF2D1F0B)
}

private val DarkScheme = darkColorScheme(
    primary = RemoteColors.AccentCyan,
    onPrimary = Color(0xFF06131E),
    secondary = RemoteColors.BoostOrange,
    onSecondary = Color.White,
    background = RemoteColors.Background,
    onBackground = RemoteColors.TextPrimary,
    surface = RemoteColors.Surface,
    onSurface = RemoteColors.TextPrimary,
    surfaceVariant = RemoteColors.SurfaceElevated,
    onSurfaceVariant = RemoteColors.TextSecondary,
    outline = RemoteColors.Border,
    error = RemoteColors.PowerOff,
)

@Composable
fun ActivaFanRemoteTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkScheme,
        content = content,
    )
}
