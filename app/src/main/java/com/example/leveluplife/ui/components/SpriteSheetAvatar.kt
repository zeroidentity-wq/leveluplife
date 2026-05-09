package com.example.leveluplife.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

// ─────────────────────────────────────────────────────────────────────────────
// Model
// ─────────────────────────────────────────────────────────────────────────────

/**
 * Descrie o animatie de tip sprite sheet.
 *
 * Convenția: PNG cu frame-uri aranjate pe orizontală (row strip), toate
 * frame-urile având aceeași dimensiune. Aceasta este ieșirea standard Aseprite
 * ("Export Sprite Sheet" → horizontal strip).
 *
 * @param resId resursa PNG din `res/drawable-nodpi/`
 * @param frameCount câte frame-uri conține strip-ul
 * @param frameSize dimensiunea unui frame în pixeli (pack-ul Zerie = 100)
 * @param frameDelayMs viteza animației
 * @param tint opțional — culoare aplicată ca overlay (de ex. roșu când e rănit)
 */
data class SpriteAnimation(
    @param:DrawableRes val resId: Int,
    val frameCount: Int,
    val frameSize: Int = 100,
    val frameDelayMs: Long = 150L,
    val tint: Color? = null
)

// ─────────────────────────────────────────────────────────────────────────────
// Composable
// ─────────────────────────────────────────────────────────────────────────────

/**
 * Randeaza un sprite sheet animat cu frame-uri aranjate orizontal.
 *
 * Folosește [Canvas] + `drawImage(srcOffset, srcSize, dstSize)` pentru a extrage
 * frame-ul curent. [FilterQuality.None] păstrează pixelii crispi la upscale
 * (essential pentru pixel art).
 */
@Composable
fun SpriteSheetAvatar(
    animation: SpriteAnimation,
    minSizeDp: Int = 96,
    label: String? = null,
    labelColor: Color = Color.White,
    modifier: Modifier = Modifier
) {
    val image: ImageBitmap = ImageBitmap.imageResource(id = animation.resId)

    var frameIndex by remember(animation) { mutableIntStateOf(0) }

    LaunchedEffect(animation) {
        while (true) {
            delay(animation.frameDelayMs)
            frameIndex = (frameIndex + 1) % animation.frameCount
        }
    }

    Column(
        modifier = modifier
            .border(width = 1.dp, color = labelColor.copy(alpha = 0.5f))
            .padding(horizontal = 8.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Canvas-ul se adapteaza la inaltimea disponibila (dictata de coloana
        // dreapta din CharacterPanel via IntrinsicSize.Min + fillMaxHeight).
        // defaultMinSize = floor pentru cazul in care caller-ul nu da constraint
        // de inaltime (fallback preview, etc.).
        Canvas(
            modifier = Modifier
                .weight(1f, fill = true)
                .defaultMinSize(minWidth = minSizeDp.dp, minHeight = minSizeDp.dp)
                .aspectRatio(1f, matchHeightConstraintsFirst = true)
        ) {
            drawImage(
                image = image,
                srcOffset = IntOffset(x = frameIndex * animation.frameSize, y = 0),
                srcSize = IntSize(animation.frameSize, animation.frameSize),
                dstSize = IntSize(size.width.toInt(), size.height.toInt()),
                filterQuality = FilterQuality.None
            )
        }

        if (label != null) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = label,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                fontSize = 8.sp,
                color = labelColor.copy(alpha = 0.80f)
            )
        }
    }
}