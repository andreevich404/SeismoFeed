package com.example.seismofeed.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightScheme = lightColorScheme(
    primary = Color(0xFF204F90),
    primaryContainer = Color(0xFFDCE8FF),
    onPrimaryContainer = Color(0xFF153968),
    secondaryContainer = Color(0xFFDFEBFB),
    onSecondaryContainer = Color(0xFF173960),
    tertiaryContainer = Color(0xFFFFE5CE),
    onTertiaryContainer = Color(0xFF66340C),
    background = Color(0xFFF1F5FA),
    onBackground = StationBlue,
    surface = Color.White,
    onSurface = StationBlue,
    surfaceVariant = Color(0xFFE6EDF5),
    onSurfaceVariant = Color(0xFF4C5E75),
    outline = Color(0xFF687990),
    outlineVariant = Color(0xFFD8E2EF),
)

private val DarkScheme = darkColorScheme(
    primary = Color(0xFFA9CBFF),
    primaryContainer = Color(0xFF214372),
    onPrimaryContainer = Color(0xFFDCE8FF),
    secondaryContainer = Color(0xFF253951),
    onSecondaryContainer = Color(0xFFDEEAFF),
    tertiaryContainer = Color(0xFF5A371E),
    onTertiaryContainer = Color(0xFFFFE5CE),
    background = Color(0xFF101929),
    onBackground = StationWhite,
    surface = Color(0xFF172235),
    onSurface = StationWhite,
    surfaceVariant = Color(0xFF243249),
    onSurfaceVariant = Color(0xFFBDCDE3),
    outline = Color(0xFF8A9BB3),
    outlineVariant = Color(0xFF384760),
)

@Composable
fun SeismoFeedTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (isSystemInDarkTheme()) DarkScheme else LightScheme,
        typography = Typography,
        content = content,
    )
}
