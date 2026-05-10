package com.example.leveluplife.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun ScanlineOverlay(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val spacing = 4.dp.toPx()
        var y = 0f
        while (y < size.height) {
            drawLine(
                color       = Color.Black.copy(alpha = 0.20f),
                start       = Offset(0f, y),
                end         = Offset(size.width, y),
                strokeWidth = 1.8f
            )
            y += spacing
        }
    }
}

@Composable
fun rememberPulseAlpha(
    minAlpha: Float = 0.25f,
    maxAlpha: Float = 1.0f,
    durationMillis: Int = 550
): Float {
    val transition = rememberInfiniteTransition(label = "pulse")
    val alpha by transition.animateFloat(
        initialValue  = minAlpha,
        targetValue   = maxAlpha,
        animationSpec = infiniteRepeatable(
            animation  = tween(durationMillis, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseAlpha"
    )
    return alpha
}

@Composable
fun rememberBlinkVisible(intervalMillis: Int = 600): Boolean {
    val transition = rememberInfiniteTransition(label = "blink")
    val progress by transition.animateFloat(
        initialValue  = 0f,
        targetValue   = 1f,
        animationSpec = infiniteRepeatable(
            animation  = tween(intervalMillis, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "blinkProgress"
    )
    return progress > 0.5f
}

@Composable
fun rememberShakeOffset(active: Boolean, amplitude: Float = 6f, durationMillis: Int = 80): Float {
    val transition = rememberInfiniteTransition(label = "shake")
    val offset by transition.animateFloat(
        initialValue  = -amplitude,
        targetValue   = amplitude,
        animationSpec = infiniteRepeatable(
            animation  = tween(durationMillis, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "shakeOffset"
    )
    return if (active) offset else 0f
}

// ─────────────────────────────────────────────────────────────────────────────
// Particle effects — confetti pixel art pentru level up
// ─────────────────────────────────────────────────────────────────────────────

private data class Particle(
    val angle: Float,
    val speed: Float,
    val color: Color,
    val size:  Float,
    val delay: Float
)

private val particleColors = listOf(
    Color(0xFFFFD700), Color(0xFFFFCC00), Color(0xFF33FF66),
    Color(0xFFE8E8E8), Color(0xFFFF8800), Color(0xFF00FFCC)
)

/**
 * Efect de particule pixel art care explodeaza din centrul containerului.
 * Foloseste [particleKey] pentru a reporni animatia la fiecare level-up nou.
 */
@Composable
fun PixelParticles(
    active: Boolean,
    modifier: Modifier = Modifier,
    particleKey: Any = Unit
) {
    if (!active) return

    val progress = remember(particleKey) { Animatable(0f) }

    LaunchedEffect(particleKey) {
        progress.animateTo(
            targetValue   = 1f,
            animationSpec = tween(durationMillis = 1800, easing = LinearEasing)
        )
    }

    val particles = remember(particleKey) {
        List(40) { i ->
            Particle(
                angle = (i * (360f / 40f) + (Math.random() * 18.0 - 9.0)).toFloat() * (PI.toFloat() / 180f),
                speed = (0.15f + Math.random() * 0.85f).toFloat(),
                color = particleColors[i % particleColors.size],
                size  = (3f + Math.random() * 5f).toFloat(),
                delay = (Math.random() * 0.35f).toFloat()
            )
        }
    }

    val p = progress.value

    Canvas(modifier = modifier) {
        val cx   = size.width  / 2f
        val cy   = size.height / 2f
        val maxR = minOf(size.width, size.height) * 0.50f

        particles.forEach { particle ->
            val effective = 1f - particle.delay
            val t = if (effective <= 0f) 0f
                    else ((p - particle.delay) / effective).coerceIn(0f, 1f)
            if (t <= 0f) return@forEach

            val dist = particle.speed * maxR * t
            val x    = cx + cos(particle.angle) * dist
            val y    = cy + sin(particle.angle) * dist + 260f * t * t
            val alpha = (1f - t * t).coerceIn(0f, 1f)
            val sz   = particle.size.dp.toPx()

            drawRect(
                color   = particle.color.copy(alpha = alpha),
                topLeft = Offset(x - sz / 2f, y - sz / 2f),
                size    = Size(sz, sz)
            )
        }
    }
}
