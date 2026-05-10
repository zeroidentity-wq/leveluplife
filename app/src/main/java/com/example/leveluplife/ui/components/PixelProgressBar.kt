package com.example.leveluplife.ui.components

import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Bara de progres in stil 8-bit: segmente blocky cu spatii intre ele.
 * Cand [animated] = true, segmentele se umple gradual (700ms) si
 * [onSegmentFilled] e apelat la fiecare segment nou completat.
 */
@Composable
fun PixelProgressBar(
    current: Int,
    max: Int,
    color: Color,
    modifier: Modifier = Modifier,
    height: Dp = 14.dp,
    segments: Int = 20,
    animated: Boolean = false,
    onSegmentFilled: (() -> Unit)? = null
) {
    val safeMax = if (max <= 0) 1 else max

    val animatedCurrent by animateIntAsState(
        targetValue   = current,
        animationSpec = if (animated) tween(durationMillis = 700) else snap(),
        label         = "progressBar"
    )
    val displayCurrent = if (animated) animatedCurrent else current

    val filled = ((displayCurrent.toFloat() / safeMax.toFloat()) * segments)
        .toInt()
        .coerceIn(0, segments)

    // Apeleaza onSegmentFilled cand barele cresc (nu la prima randare)
    val prevFilled = remember { mutableIntStateOf(-1) }
    LaunchedEffect(filled) {
        val prev = prevFilled.intValue
        prevFilled.intValue = filled
        if (prev >= 0 && filled > prev) onSegmentFilled?.invoke()
    }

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
