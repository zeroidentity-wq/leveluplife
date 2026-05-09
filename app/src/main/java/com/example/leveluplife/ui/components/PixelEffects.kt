package com.example.leveluplife.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/**
 * Suprapunere CRT "scanlines" — linii orizontale subtile pentru efect de televizor retro.
 * Plaseaza deasupra intregului continut al ecranului.
 */
@Composable
fun ScanlineOverlay(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val spacing = 4.dp.toPx()
        var y = 0f
        while (y < size.height) {
            drawLine(
                color = Color.Black.copy(alpha = 0.20f),
                start = Offset(0f, y),
                end = Offset(size.width, y),
                strokeWidth = 1.8f
            )
            y += spacing
        }
    }
}

/**
 * Returneaza un alpha animat care pulseaza (min → max → min) — util la HP critic sau deadline expirat.
 */
@Composable
fun rememberPulseAlpha(
    minAlpha: Float = 0.25f,
    maxAlpha: Float = 1.0f,
    durationMillis: Int = 550
): Float {
    val transition = rememberInfiniteTransition(label = "pulse")
    val alpha by transition.animateFloat(
        initialValue = minAlpha,
        targetValue  = maxAlpha,
        animationSpec = infiniteRepeatable(
            animation  = tween(durationMillis, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseAlpha"
    )
    return alpha
}

/**
 * Returneaza `true`/`false` alternativ la interval — efect de cursor care clipeste.
 */
@Composable
fun rememberBlinkVisible(intervalMillis: Int = 600): Boolean {
    val transition = rememberInfiniteTransition(label = "blink")
    val progress by transition.animateFloat(
        initialValue = 0f,
        targetValue  = 1f,
        animationSpec = infiniteRepeatable(
            animation  = tween(intervalMillis, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "blinkProgress"
    )
    return progress > 0.5f
}

/**
 * Returneaza o valoare de offset orizontal care oscileaza — efect de "shake".
 * Activ cand [active] == true, altfel returneaza 0f.
 */
@Composable
fun rememberShakeOffset(active: Boolean, amplitude: Float = 6f, durationMillis: Int = 80): Float {
    val transition = rememberInfiniteTransition(label = "shake")
    val offset by transition.animateFloat(
        initialValue = -amplitude,
        targetValue  = amplitude,
        animationSpec = infiniteRepeatable(
            animation  = tween(durationMillis, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "shakeOffset"
    )
    return if (active) offset else 0f
}
