package com.example.leveluplife.ui.components

import android.content.Context
import android.media.MediaPlayer
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner

/**
 * Wrapper MediaPlayer pentru muzica ambientala in loop.
 * Cauta automat res/raw/ambient_music (ogg/mp3).
 * Daca fisierul nu exista, toate operatiile sunt no-op.
 * Adauga fisierul audio la: app/src/main/res/raw/ambient_music.ogg
 */
class MusicPlayer(private val context: Context) {
    private var player: MediaPlayer? = null

    fun start() {
        if (player?.isPlaying == true) return
        val resId = context.resources.getIdentifier("ambient_music", "raw", context.packageName)
        if (resId == 0) return
        runCatching {
            player = player ?: MediaPlayer.create(context, resId)?.apply {
                isLooping = true
                setVolume(0.20f, 0.20f)
            }
            player?.start()
        }
    }

    fun pause() { runCatching { if (player?.isPlaying == true) player?.pause() } }

    fun release() {
        runCatching { player?.release() }
        player = null
    }
}

data class MusicState(val isEnabled: Boolean, val toggle: () -> Unit)

/**
 * Creeaza si gestioneaza [MusicPlayer] cu:
 * - persistenta toggle in SharedPreferences ("music_settings")
 * - pause/resume automat la lifecycle ON_PAUSE / ON_RESUME
 * - release la distrugerea compositiei
 */
@Composable
fun rememberMusicState(): MusicState {
    val context   = LocalContext.current
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val prefs     = remember { context.getSharedPreferences("music_settings", Context.MODE_PRIVATE) }

    var isEnabled by remember { mutableStateOf(prefs.getBoolean("music_enabled", false)) }
    val musicPlayer = remember { MusicPlayer(context) }

    DisposableEffect(lifecycle) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> if (isEnabled) musicPlayer.start()
                Lifecycle.Event.ON_PAUSE  -> musicPlayer.pause()
                else -> Unit
            }
        }
        lifecycle.addObserver(observer)
        if (isEnabled) musicPlayer.start()
        onDispose {
            lifecycle.removeObserver(observer)
            musicPlayer.release()
        }
    }

    return MusicState(
        isEnabled = isEnabled,
        toggle    = {
            val newVal = !isEnabled
            isEnabled  = newVal
            prefs.edit().putBoolean("music_enabled", newVal).apply()
            if (newVal) musicPlayer.start() else musicPlayer.pause()
        }
    )
}
