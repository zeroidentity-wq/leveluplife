package com.example.leveluplife.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val RetroColorScheme = darkColorScheme(
    primary          = PixelGreen,
    onPrimary        = PixelBlack,
    secondary        = PixelYellow,
    onSecondary      = PixelBlack,
    tertiary         = PixelBlue,
    onTertiary       = PixelBlack,
    background       = PixelBlack,
    onBackground     = PixelWhite,
    surface          = PixelDarkGray,
    onSurface        = PixelWhite,
    surfaceVariant   = PixelGray,
    onSurfaceVariant = PixelLightGray,
    error            = PixelRed,
    onError          = PixelWhite
)

@Composable
fun LevelUPLifeTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = RetroColorScheme,
        typography  = Typography,
        content     = content
    )
}
