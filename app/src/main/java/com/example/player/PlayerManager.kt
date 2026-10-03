package com.example.player

import android.content.Context
import android.net.Uri
import androidx.annotation.OptIn
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.File

data class PlaybackState(
    val isPlaying: Boolean = false,
    val currentPositionMs: Long = 0L,
    val durationMs: Long = 0L,
    val isBuffering: Boolean = false,
    val playbackSpeed: Float = 1.0f,
    val isMuted: Boolean = false,
    val isLooping: Boolean = false,
    val isAudioOnly: Boolean = false,
    val error: String? = null
)

class PlayerManager(private val context: Context) {

    private var exoPlayer: ExoPlayer? = null
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private var progressJob: Job? = null

    private val _playbackState = MutableStateFlow(PlaybackState())
    val playbackState = _playbackState.asStateFlow()

    fun getPlayer(): ExoPlayer {
        return exoPlayer ?: createPlayer().also { exoPlayer = it }
    }

    private fun createPlayer(): ExoPlayer {
        val player = ExoPlayer.Builder(context).build()
        player.addListener(object : Player.Listener {
            override fun onIsPlayingChanged(isPlaying: Boolean) {
                _playbackState.value = _playbackState.value.copy(
                    isPlaying = isPlaying,
                    durationMs = player.duration.coerceAtLeast(0L)
                )
                if (isPlaying) {
                    startProgressTracker()
                } else {
                    stopProgressTracker()
                }
            }

            override fun onPlaybackStateChanged(playbackState: Int) {
                val isBuffering = playbackState == Player.STATE_BUFFERING
                val isEnded = playbackState == Player.STATE_ENDED
                val duration = player.duration.coerceAtLeast(0L)

                _playbackState.value = _playbackState.value.copy(
                    isBuffering = isBuffering,
                    durationMs = duration
                )

                if (isEnded) {
                    stopProgressTracker()
                    _playbackState.value = _playbackState.value.copy(isPlaying = false)
                }
            }

            override fun onPlayerError(error: androidx.media3.common.PlaybackException) {
                _playbackState.value = _playbackState.value.copy(
                    error = error.localizedMessage ?: "Playback error",
                    isPlaying = false,
                    isBuffering = false
                )
            }
        })
        return player
    }

    fun playMedia(mediaPathOrUrl: String, isAudio: Boolean = false) {
        val player = getPlayer()
        val uri = if (mediaPathOrUrl.startsWith("http://") || mediaPathOrUrl.startsWith("https://")) {
            Uri.parse(mediaPathOrUrl)
        } else {
            Uri.fromFile(File(mediaPathOrUrl))
        }

        val mediaItem = MediaItem.fromUri(uri)
        player.setMediaItem(mediaItem)
        player.prepare()
        player.playWhenReady = true

        _playbackState.value = _playbackState.value.copy(
            isAudioOnly = isAudio,
            error = null
        )
    }

    fun togglePlayPause() {
        val player = exoPlayer ?: return
        if (player.isPlaying) {
            player.pause()
        } else {
            player.play()
        }
    }

    fun seekTo(positionMs: Long) {
        exoPlayer?.seekTo(positionMs)
        _playbackState.value = _playbackState.value.copy(currentPositionMs = positionMs)
    }

    fun seekForward(deltaMs: Long = 10000L) {
        val player = exoPlayer ?: return
        val newPos = (player.currentPosition + deltaMs).coerceAtMost(player.duration.coerceAtLeast(0L))
        player.seekTo(newPos)
    }

    fun seekBackward(deltaMs: Long = 10000L) {
        val player = exoPlayer ?: return
        val newPos = (player.currentPosition - deltaMs).coerceAtLeast(0L)
        player.seekTo(newPos)
    }

    fun setSpeed(speed: Float) {
        val player = exoPlayer ?: return
        player.playbackParameters = PlaybackParameters(speed)
        _playbackState.value = _playbackState.value.copy(playbackSpeed = speed)
    }

    fun toggleMute() {
        val player = exoPlayer ?: return
        val currentlyMuted = _playbackState.value.isMuted
        if (currentlyMuted) {
            player.volume = 1.0f
            _playbackState.value = _playbackState.value.copy(isMuted = false)
        } else {
            player.volume = 0.0f
            _playbackState.value = _playbackState.value.copy(isMuted = true)
        }
    }

    fun toggleLoop() {
        val player = exoPlayer ?: return
        val newLoop = !_playbackState.value.isLooping
        player.repeatMode = if (newLoop) Player.REPEAT_MODE_ONE else Player.REPEAT_MODE_OFF
        _playbackState.value = _playbackState.value.copy(isLooping = newLoop)
    }

    private fun startProgressTracker() {
        progressJob?.cancel()
        progressJob = scope.launch {
            while (isActive) {
                exoPlayer?.let { player ->
                    _playbackState.value = _playbackState.value.copy(
                        currentPositionMs = player.currentPosition.coerceAtLeast(0L),
                        durationMs = player.duration.coerceAtLeast(0L)
                    )
                }
                delay(200)
            }
        }
    }

    private fun stopProgressTracker() {
        progressJob?.cancel()
        progressJob = null
    }

    fun release() {
        stopProgressTracker()
        scope.cancel()
        exoPlayer?.release()
        exoPlayer = null
    }
}
