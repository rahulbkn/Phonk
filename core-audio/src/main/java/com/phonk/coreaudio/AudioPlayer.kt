package com.phonk.coreaudio

import android.content.Context
import android.media.MediaPlayer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class AudioPlayer(private val context: Context) {
    private var mediaPlayer: MediaPlayer? = null
    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying

    fun play(uri: android.net.Uri) {
        stop()
        mediaPlayer = MediaPlayer().also { player ->
            player.setDataSource(context, uri)
            player.setOnPreparedListener {
                it.start()
                _isPlaying.value = true
            }
            player.setOnCompletionListener {
                _isPlaying.value = false
            }
            player.prepareAsync()
        }
    }

    fun pause() {
        mediaPlayer?.pause()
        _isPlaying.value = false
    }

    fun stop() {
        mediaPlayer?.stop()
        mediaPlayer?.release()
        mediaPlayer = null
        _isPlaying.value = false
    }

    fun currentPositionMs(): Long = mediaPlayer?.currentPosition?.toLong() ?: 0L

    fun durationMs(): Long = mediaPlayer?.duration?.toLong() ?: 0L
}
