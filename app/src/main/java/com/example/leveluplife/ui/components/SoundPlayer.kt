package com.example.leveluplife.ui.components

import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

class SoundPlayer(context: Context) {

    private val toneGen: ToneGenerator? = runCatching {
        ToneGenerator(AudioManager.STREAM_NOTIFICATION, 70)
    }.getOrNull()

    fun playTaskComplete() = play(ToneGenerator.TONE_PROP_BEEP,              130)
    fun playLevelUp()      = play(ToneGenerator.TONE_CDMA_ABBR_INTERCEPT,    450)
    fun playPenalty()      = play(ToneGenerator.TONE_PROP_NACK,              320)
    fun playHpRegen()      = play(ToneGenerator.TONE_PROP_ACK,               180)
    fun playAchievement()  = play(ToneGenerator.TONE_CDMA_SOFT_ERROR_LITE,   550)
    fun playXpTick()       = play(ToneGenerator.TONE_PROP_BEEP2,              45)

    private fun play(tone: Int, durationMs: Int) =
        runCatching { toneGen?.startTone(tone, durationMs) }

    fun release() = runCatching { toneGen?.release() }
}

@Composable
fun rememberSoundPlayer(): SoundPlayer {
    val context = LocalContext.current
    val player = remember { SoundPlayer(context) }
    DisposableEffect(Unit) {
        onDispose { player.release() }
    }
    return player
}
