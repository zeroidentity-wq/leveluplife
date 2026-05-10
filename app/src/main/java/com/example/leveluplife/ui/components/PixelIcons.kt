package com.example.leveluplife.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun PixelIconButton(
    onClick: () -> Unit,
    borderColor: Color,
    modifier: Modifier = Modifier,
    background: Color = Color.Transparent,
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier
            .background(background)
            .border(1.dp, borderColor)
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center,
        content = { content() }
    )
}

/** ♪ Music note when enabled, note + mute slash when disabled */
@Composable
fun PixelMusicIcon(enabled: Boolean, color: Color, iconSize: Dp = 15.dp) {
    val noteColor = if (enabled) color else color.copy(alpha = 0.30f)
    Canvas(modifier = Modifier.size(iconSize)) {
        val u = size.width / 10f
        // Vertical stem (right side)
        drawRect(noteColor, topLeft = Offset(6f * u, 0f), size = Size(1.6f * u, 6.8f * u))
        // Horizontal flag at top
        drawRect(noteColor, topLeft = Offset(3f * u, 0f), size = Size(3.6f * u, 1.6f * u))
        // Note head (chunky pixel block)
        drawRect(noteColor, topLeft = Offset(1.8f * u, 6.2f * u), size = Size(4.4f * u, 2.8f * u))
        // Mute slash
        if (!enabled) {
            drawLine(
                color = color,
                start = Offset(size.width * 0.88f, 0f),
                end = Offset(size.width * 0.02f, size.height),
                strokeWidth = u * 2f
            )
        }
    }
}

/** ≡ Three decreasing horizontal bars — Sort */
@Composable
fun PixelSortIcon(color: Color, iconSize: Dp = 15.dp) {
    Canvas(modifier = Modifier.size(iconSize)) {
        val w = size.width
        val h = size.height
        val lh = h * 0.20f
        // Full-width line
        drawRect(color, topLeft = Offset(0f, 0f), size = Size(w, lh))
        // 72% centered
        drawRect(color, topLeft = Offset(w * 0.14f, h * 0.40f), size = Size(w * 0.72f, lh))
        // 44% centered
        drawRect(color, topLeft = Offset(w * 0.28f, h * 0.80f), size = Size(w * 0.44f, lh))
    }
}

/** 🔖 Bookmark ribbon with content lines — Templates */
@Composable
fun PixelTemplatesIcon(color: Color, iconSize: Dp = 15.dp) {
    Canvas(modifier = Modifier.size(iconSize)) {
        val w = size.width
        val h = size.height
        // Bookmark shape (rectangle with V cutout at bottom)
        val bookmarkPath = Path().apply {
            moveTo(w * 0.08f, 0f)
            lineTo(w * 0.92f, 0f)
            lineTo(w * 0.92f, h)
            lineTo(w * 0.50f, h * 0.70f)
            lineTo(w * 0.08f, h)
            close()
        }
        drawPath(bookmarkPath, color)
        // Content lines etched in contrasting color
        val ink = Color.Black.copy(alpha = 0.50f)
        drawRect(ink, topLeft = Offset(w * 0.22f, h * 0.16f), size = Size(w * 0.56f, h * 0.09f))
        drawRect(ink, topLeft = Offset(w * 0.22f, h * 0.31f), size = Size(w * 0.56f, h * 0.09f))
        drawRect(ink, topLeft = Offset(w * 0.22f, h * 0.46f), size = Size(w * 0.38f, h * 0.09f))
    }
}

/** ✚ Plus cross — Add */
@Composable
fun PixelAddIcon(color: Color, iconSize: Dp = 15.dp) {
    Canvas(modifier = Modifier.size(iconSize)) {
        val w = size.width
        val h = size.height
        val t = w * 0.30f
        drawRect(color, topLeft = Offset(0f, h * 0.5f - t * 0.5f), size = Size(w, t))
        drawRect(color, topLeft = Offset(w * 0.5f - t * 0.5f, 0f), size = Size(t, h))
    }
}