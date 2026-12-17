package com.rakshith.mypersonalos.ui.readlisten.playback

import android.content.ComponentName
import android.content.Context
import androidx.annotation.OptIn
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.google.common.util.concurrent.ListenableFuture
import com.google.common.util.concurrent.MoreExecutors
import com.rakshith.mypersonalos.ui.readlisten.data.ReadingItemEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class PlaybackState(
    val mediaId: String? = null,
    val title: String = "",
    val source: String = "",
    val isPlaying: Boolean = false,
    val isBuffering: Boolean = false,
    val positionMillis: Long = 0L,
    val durationMillis: Long = 0L
)

/**
 * One application-scoped controller. The actual player lives in
 * PodcastPlaybackService so audio survives the screen being closed.
 */
@OptIn(UnstableApi::class)
object PlaybackManager {
    private var appContext: Context? = null
    private var controller: MediaController? = null
    private var controllerFuture: ListenableFuture<MediaController>? = null
    private var initialized = false
    private var pendingItem: ReadingItemEntity? = null

    private val _state = MutableStateFlow(PlaybackState())
    val state: StateFlow<PlaybackState> = _state.asStateFlow()

    private val listener = object : Player.Listener {
        override fun onEvents(player: Player, events: Player.Events) {
            updateState(player)
        }
    }

    fun initialize(context: Context) {
        val application = context.applicationContext
        appContext = application
        if (initialized) return
        initialized = true
        val token = SessionToken(
            application,
            ComponentName(application, PodcastPlaybackService::class.java)
        )
        val future = MediaController.Builder(application, token).buildAsync()
        controllerFuture = future
        future.addListener(
            {
                runCatching { future.get() }.onSuccess { mediaController ->
                    controller = mediaController
                    mediaController.addListener(listener)
                    pendingItem?.let { item ->
                        pendingItem = null
                        startItem(mediaController, item)
                    }
                    updateState(mediaController)
                }
            },
            MoreExecutors.directExecutor()
        )
    }

    fun play(item: ReadingItemEntity) {
        val context = appContext
        if (context == null) {
            pendingItem = item
            return
        }
        initialize(context)
        val controller = controller
        if (controller == null) {
            pendingItem = item
            return
        }
        startItem(controller, item)
    }

    private fun startItem(controller: MediaController, item: ReadingItemEntity) {
        val audioUrl = item.audioUrl ?: return
        val mediaItem = MediaItem.Builder()
            .setMediaId(item.id)
            .setUri(audioUrl)
            .setMediaMetadata(
                MediaMetadata.Builder()
                    .setTitle(item.title)
                    .setArtist(item.sourceTitle)
                    .setIsBrowsable(false)
                    .setIsPlayable(true)
                    .build()
            )
            .build()
        controller.setMediaItem(mediaItem)
        controller.prepare()
        controller.play()
    }

    fun togglePlayPause() {
        val controller = controller ?: return
        when {
            controller.isPlaying -> controller.pause()
            controller.playbackState == Player.STATE_IDLE -> {
                controller.prepare()
                controller.play()
            }
            controller.playbackState == Player.STATE_ENDED -> {
                controller.seekTo(0)
                controller.play()
            }
            else -> controller.play()
        }
    }

    fun pause() {
        controller?.pause()
    }

    fun seekTo(positionMillis: Long) {
        controller?.seekTo(positionMillis.coerceAtLeast(0L))
    }

    fun seekToFraction(fraction: Float) {
        val controller = controller ?: return
        val duration = controller.duration
        if (duration > 0L) {
            controller.seekTo((duration * fraction.coerceIn(0f, 1f)).toLong())
        }
    }

    fun currentPositionMillis(): Long = controller?.currentPosition?.coerceAtLeast(0L) ?: 0L

    fun currentDurationMillis(): Long = controller?.duration?.takeIf { it > 0L } ?: 0L

    fun stop() {
        val controller = controller ?: return
        controller.stop()
        controller.clearMediaItems()
        _state.value = PlaybackState()
    }

    private fun updateState(player: Player) {
        val item = player.currentMediaItem
        if (item == null) {
            _state.value = PlaybackState()
            return
        }
        _state.value = PlaybackState(
            mediaId = item.mediaId,
            title = item.mediaMetadata.title?.toString().orEmpty(),
            source = item.mediaMetadata.artist?.toString().orEmpty(),
            isPlaying = player.isPlaying,
            isBuffering = player.playbackState == Player.STATE_BUFFERING,
            positionMillis = player.currentPosition.coerceAtLeast(0L),
            durationMillis = player.duration.coerceAtLeast(0L)
        )
    }
}
