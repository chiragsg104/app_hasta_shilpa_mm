package com.trendpilot.app.util

import android.media.AudioAttributes
import android.media.SoundPool
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import com.trendpilot.app.R

val LocalWoodTap = compositionLocalOf<() -> Unit> { {} }

@Composable
fun rememberWoodTap(): () -> Unit {
    val context = LocalContext.current
    val soundPool = remember {
        SoundPool.Builder()
            .setMaxStreams(4)
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
            )
            .build()
    }
    val soundId = remember { soundPool.load(context, R.raw.wood_tap, 1) }

    DisposableEffect(soundPool) {
        onDispose {
            soundPool.release()
        }
    }

    return remember(soundPool, soundId) {
        {
            soundPool.play(soundId, 0.85f, 0.85f, 1, 0, 1.0f)
        }
    }
}
