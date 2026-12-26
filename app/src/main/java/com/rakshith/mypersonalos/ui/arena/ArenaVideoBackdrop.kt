package com.rakshith.mypersonalos.ui.arena

import android.content.Context
import android.database.ContentObserver
import android.graphics.Matrix
import android.graphics.SurfaceTexture
import android.media.MediaPlayer
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.util.Log
import android.view.Surface
import android.view.TextureView
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.rakshith.mypersonalos.BuildConfig
import com.rakshith.mypersonalos.R
import kotlin.coroutines.coroutineContext

/**
 * Primary Arena backdrop: real, silent, looping footage playing behind the
 * screen content.
 *
 * The bundled 9:16 MP4 loops (720x1280, 10 s Formula 1 and 12 s cricket) are
 * decoded by a muted [MediaPlayer] rendered through a centre-cropped
 * [TextureView]. Playback:
 *  - starts/pauses with the screen lifecycle (RULE: pause whenever not RESUMED),
 *  - pauses/does not start when system animations are disabled
 *    ("Remove animations" / animator scale 0), leaving a static frame (the
 *    bundled footage poster before playback or the last decoded frame after),
 *  - pauses when Compose's [MotionDurationScale] is 0,
 *  - releases the decoder when the tab leaves composition, and
 *  - falls back to the Compose-drawn [ArenaBackdrop] if decoding fails.
 *
 * The bundled poster frame is always composed underneath, so there is no blank
 * frame while the first video frame is prepared or while playback is disabled.
 */
@Composable
fun ArenaVideoBackdrop(
    tab: ArenaTab,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var resumed by remember(lifecycleOwner) {
        mutableStateOf(lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED))
    }
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, _ ->
            val nowResumed = lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)
            if (resumed != nowResumed) resumed = nowResumed
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    var animatorEnabled by remember { mutableStateOf(arenaAnimatorEnabled(context)) }
    DisposableEffect(context) {
        val resolver = context.contentResolver
        val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
            override fun onChange(selfChange: Boolean) {
                animatorEnabled = arenaAnimatorEnabled(context)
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

    val isPlaying = resumed && animatorEnabled && motionAllowed
    var videoFailed by remember(tab) { mutableStateOf(false) }

    Box(modifier.fillMaxSize().background(ArenaPalette.Bg)) {
        if (videoFailed) {
            // Rare decode failure: use the Compose-drawn floodlit animation instead.
            ArenaBackdrop(tab = tab, modifier = Modifier.fillMaxSize(), allowMotion = true)
        } else {
            // Real-footage poster frame under the video surface; it stays visible
            // until the first decoded frame arrives, and whenever playback is
            // disabled before the clip ever starts.
            Image(
                painter = painterResource(videoPosterRes(tab)),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
            key(tab) {
                AndroidView(
                    factory = { ctx ->
                        ArenaVideoView(
                            context = ctx,
                            resId = videoRes(tab),
                            onError = { videoFailed = true }
                        ).apply { playing = isPlaying }
                    },
                    update = { view -> view.playing = isPlaying },
                    modifier = Modifier.fillMaxSize()
                )
            }
            // Dark scrims above the video keep the header and controls legible.
            ArenaBackdropScrim(modifier = Modifier.fillMaxSize())
        }
    }
}

private fun videoRes(tab: ArenaTab): Int = when (tab) {
    ArenaTab.CRICKET -> R.raw.arena_bg_cricket
    ArenaTab.F1 -> R.raw.arena_bg_f1
}

private fun videoPosterRes(tab: ArenaTab): Int = when (tab) {
    ArenaTab.CRICKET -> R.drawable.arena_bg_cricket_poster
    ArenaTab.F1 -> R.drawable.arena_bg_f1_poster
}

private fun arenaAnimatorEnabled(context: Context): Boolean = runCatching {
    Settings.Global.getFloat(
        context.contentResolver,
        Settings.Global.ANIMATOR_DURATION_SCALE,
        1f
    ) > 0f && android.animation.ValueAnimator.areAnimatorsEnabled()
}.getOrDefault(true)

/**
 * TextureView used only as the decoded surface for the looping backdrop clip.
 * Handles its own muted, looping MediaPlayer and centre-crop transform so the
 * video always covers the full screen without distortion.
 */
private class ArenaVideoView(
    context: Context,
    private val resId: Int,
    private val onError: () -> Unit
) : TextureView(context), TextureView.SurfaceTextureListener {

    var playing: Boolean = false
        set(value) {
            if (field == value) return
            field = value
            if (value) {
                startPlaybackIfReady()
            } else {
                val wasPlaying = player?.isPlaying == true
                runCatching { player?.pause() }
                logState(if (wasPlaying) "paused" else "pause requested (not playing)")
            }
        }

    private var player: MediaPlayer? = null
    private var prepared = false
    private var videoW = 0
    private var videoH = 0

    private fun logState(message: String) {
        if (BuildConfig.DEBUG) {
            val name = runCatching { resources.getResourceEntryName(resId) }.getOrDefault("?")
            Log.d("ArenaVideo", "$name: $message")
        }
    }

    init {
        // Keep the static poster visible until the first decoded frame arrives.
        isOpaque = false
        surfaceTextureListener = this
    }

    override fun onSurfaceTextureAvailable(surface: SurfaceTexture, width: Int, height: Int) {
        startPlayer(surface)
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        val surface = surfaceTexture
        if (surface != null && player == null) startPlayer(surface)
    }

    private fun startPlayer(surface: SurfaceTexture) {
        if (player != null) return
        val mp = MediaPlayer()
        player = mp
        try {
            context.resources.openRawResourceFd(resId).use { afd ->
                mp.setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
            }
            mp.setSurface(Surface(surface))
            mp.isLooping = true
            mp.setVolume(0f, 0f)
            mp.setOnVideoSizeChangedListener { _, w, h ->
                if (w > 0 && h > 0) {
                    videoW = w
                    videoH = h
                    applyCrop()
                }
            }
            mp.setOnPreparedListener { p ->
                prepared = true
                if (p.videoWidth > 0 && p.videoHeight > 0) {
                    videoW = p.videoWidth
                    videoH = p.videoHeight
                }
                applyCrop()
                if (playing) {
                    runCatching { p.start() }.onFailure { notifyError() }
                    logState("started")
                } else {
                    logState("prepared; waiting for play")
                }
            }
            mp.setOnErrorListener { _, what, extra ->
                logState("MediaPlayer error what=$what extra=$extra")
                notifyError()
                true
            }
            mp.prepareAsync()
        } catch (_: Throwable) {
            releasePlayer()
            notifyError()
        }
    }

    private fun notifyError() {
        post { onError() }
    }

    private fun startPlaybackIfReady() {
        val mp = player
        if (mp != null && prepared && !mp.isPlaying) {
            runCatching { mp.start() }
                .onSuccess { logState("started") }
                .onFailure { notifyError() }
        }
    }

    private fun applyCrop() {
        val vw = videoW
        val vh = videoH
        val w = width
        val h = height
        if (vw <= 0 || vh <= 0 || w <= 0 || h <= 0) return
        val viewAspect = w.toFloat() / h
        val videoAspect = vw.toFloat() / vh
        val sx: Float
        val sy: Float
        if (videoAspect > viewAspect) {
            sx = videoAspect / viewAspect
            sy = 1f
        } else {
            sx = 1f
            sy = viewAspect / videoAspect
        }
        val matrix = Matrix()
        matrix.setScale(sx, sy, w / 2f, h / 2f)
        setTransform(matrix)
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        applyCrop()
    }

    override fun onSurfaceTextureSizeChanged(surface: SurfaceTexture, width: Int, height: Int) {
        applyCrop()
    }

    override fun onSurfaceTextureDestroyed(surface: SurfaceTexture): Boolean {
        releasePlayer()
        return true
    }

    override fun onSurfaceTextureUpdated(surface: SurfaceTexture) {}

    override fun onDetachedFromWindow() {
        // Pause immediately and release the decoder; reattaching starts a fresh one.
        runCatching { if (player?.isPlaying == true) player?.pause() }
        releasePlayer()
        super.onDetachedFromWindow()
    }

    private fun releasePlayer() {
        val mp = player ?: return
        player = null
        prepared = false
        runCatching { if (mp.isPlaying) mp.stop() }
        runCatching { mp.setSurface(null) }
        runCatching { mp.reset() }
        runCatching { mp.release() }
        logState("released")
    }
}
