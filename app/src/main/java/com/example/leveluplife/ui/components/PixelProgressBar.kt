package com.example.leveluplife.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Bara de progres in stil 8-bit: segmente blocky cu spatii intre ele,
 * fara RoundedCornerShape — borduri patrate aspre.
 */
@Composable
fun PixelProgressBar(
    current: Int,
    max: Int,
    color: Color,
    modifier: Modifier = Modifier,
    height: Dp = 14.dp,
    segments: Int = 20
) {
    val safeMax = if (max <= 0) 1 else max
    val filled = ((current.toFloat() / safeMax.toFloat()) * segments)
        .toInt()
        .coerceIn(0, segments)

    Row(
        modifier = modifier
            .height(height)
            .border(width = 2.dp, color = color.copy(alpha = 0.6f))
            .padding(2.dp),
        horizontalArrangement = Arrangement.spacedBy(1.dp)
    ) {
        repeat(segments) { index ->
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .background(
                        if (index < filled) color
                        else color.copy(alpha = 0.12f)
                    )
            )
        }
    }
}
