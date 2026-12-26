package com.rakshith.mypersonalos.ui.arena

import android.content.Context
import android.database.ContentObserver
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.rakshith.mypersonalos.BuildConfig
import com.rakshith.mypersonalos.R
import kotlin.coroutines.coroutineContext

/**
 * Real Formula 1 engine loop for the Arena Formula 1 tab only.
 *
 * The short Williams-Renault FW18 pass-by loop (arena_f1_engine.m4a, CC BY-SA
 * recording from Wikimedia Commons) plays quietly on the media stream while:
 *  - the Formula 1 tab is showing (the composable leaves composition on
 *    Cricket, so the player is released and Cricket stays silent),
 *  - the screen lifecycle is RESUMED (backgrounding pauses playback), and
 *  - animations are enabled (same rule as the Arena backdrop video).
 *
 * The user's mute toggle is handled by the caller through [enabled]; playback
 * uses USAGE_MEDIA / CONTENT_TYPE_MUSIC so the phone's media volume and mute
 * controls apply. The player is always released when this leaves composition.
 */
@Composable
fun ArenaF1EngineSound(enabled: Boolean) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var resumed by remember(lifecycleOwner) {
        mutableStateOf(lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED))
    }
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, _ ->
            val now = lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)
            if (resumed != now) resumed = now
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    var animatorEnabled by remember { mutableStateOf(engineAnimatorEnabled(context)) }
    DisposableEffect(context) {
        val resolver = context.contentResolver
        val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
            override fun onChange(selfChange: Boolean) {
                animatorEnabled = engineAnimatorEnabled(context)
            }
        }
        runCatching {
            resolver.registerContentObserver(
                Settings.Global.getUriFor(Settings.Global.ANIMATOR_DURATION_SCALE),
                false,
                observer
            )
        }
        onDispose { runCatching { resolver.unregisterContentObserver(observer) } }
    }

    var motionAllowed by remember { mutableStateOf(true) }
    LaunchedEffect(Unit) {
        val scale = coroutineContext[MotionDurationScale]
        motionAllowed = (scale == null || scale.scaleFactor > 0f) &&
            runCatching { android.animation.ValueAnimator.areAnimatorsEnabled() }.getOrDefault(true)
    }

    var player by remember { mutableStateOf<MediaPlayer?>(null) }
    DisposableEffect(Unit) {
        val mp = createEnginePlayer(context)
        player = mp
        onDispose {
            player = null
            releaseEnginePlayer(mp)
        }
    }

    val shouldPlay = enabled && resumed && animatorEnabled && motionAllowed
    LaunchedEffect(shouldPlay, player) {
        val mp = player ?: return@LaunchedEffect
        runCatching {
            if (shouldPlay) {
                if (!mp.isPlaying) {
                    mp.setVolume(ENGINE_VOLUME, ENGINE_VOLUME)
                    mp.start()
                    if (BuildConfig.DEBUG) Log.d("ArenaAudio", "f1 engine started")
                }
            } else if (mp.isPlaying) {
                mp.pause()
                if (BuildConfig.DEBUG) Log.d("ArenaAudio", "f1 engine paused")
            }
        }.onFailure {
            if (BuildConfig.DEBUG) Log.d("ArenaAudio", "f1 engine playback error: ${it.message}")
        }
    }
}

private const val ENGINE_VOLUME = 0.40f

private fun engineAnimatorEnabled(context: Context): Boolean = runCatching {
    Settings.Global.getFloat(
        context.contentResolver,
        Settings.Global.ANIMATOR_DURATION_SCALE,
        1f
    ) > 0f && android.animation.ValueAnimator.areAnimatorsEnabled()
}.getOrDefault(true)

private fun createEnginePlayer(context: Context): MediaPlayer? {
    val mp = MediaPlayer()
    return try {
        context.resources.openRawResourceFd(R.raw.arena_f1_engine).use { afd ->
            mp.setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
        }
        mp.setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                .build()
        )
        mp.isLooping = true
        mp.setVolume(ENGINE_VOLUME, ENGINE_VOLUME)
        mp.prepare()
        mp
    } catch (t: Throwable) {
        if (BuildConfig.DEBUG) Log.d("ArenaAudio", "f1 engine prepare failed: ${t.message}")
        releaseEnginePlayer(mp)
        null
    }
}

private fun releaseEnginePlayer(mp: MediaPlayer?) {
    if (mp == null) return
    runCatching { if (mp.isPlaying) mp.pause() }
    runCatching { mp.stop() }
    runCatching { mp.reset() }
    runCatching { mp.release() }
}
