package com.example.tts

import android.media.MediaPlayer
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.io.File

class AudioPlayerManager(private val coroutineScope: CoroutineScope) {

    private var mediaPlayer: MediaPlayer? = null
    private var progressJob: Job? = null

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

    private val _currentPositionMs = MutableStateFlow(0L)
    val currentPositionMs: StateFlow<Long> = _currentPositionMs.asStateFlow()

    private val _durationMs = MutableStateFlow(0L)
    val durationMs: StateFlow<Long> = _durationMs.asStateFlow()

    private var currentAudioFile: File? = null

    fun loadAudio(file: File, onLoaded: ((Long) -> Unit)? = null) {
        currentAudioFile = file
        stop()

        try {
            mediaPlayer = MediaPlayer().apply {
                setDataSource(file.absolutePath)
                prepare()
                val dur = duration.toLong()
                _durationMs.value = dur
                _currentPositionMs.value = 0L
                _isPlaying.value = false

                setOnCompletionListener {
                    _isPlaying.value = false
                    _currentPositionMs.value = _durationMs.value
                    stopProgressTracking()
                }

                setOnErrorListener { _, what, extra ->
                    Log.e("AudioPlayerManager", "MediaPlayer error what=$what extra=$extra")
                    _isPlaying.value = false
                    stopProgressTracking()
                    true
                }
            }
            onLoaded?.invoke(_durationMs.value)
        } catch (e: Exception) {
            Log.e("AudioPlayerManager", "Failed to load audio: ${e.message}")
        }
    }

    fun play() {
        val player = mediaPlayer ?: run {
            currentAudioFile?.let { loadAudio(it) }
            mediaPlayer ?: return
        }

        try {
            if (_currentPositionMs.value >= _durationMs.value && _durationMs.value > 0L) {
                player.seekTo(0)
                _currentPositionMs.value = 0L
            }
            player.start()
            _isPlaying.value = true
            startProgressTracking()
        } catch (e: Exception) {
            Log.e("AudioPlayerManager", "Play failed: ${e.message}")
        }
    }

    fun pause() {
        try {
            mediaPlayer?.let {
                if (it.isPlaying) {
                    it.pause()
                }
            }
            _isPlaying.value = false
            stopProgressTracking()
        } catch (e: Exception) {
            Log.e("AudioPlayerManager", "Pause failed: ${e.message}")
        }
    }

    fun togglePlayPause() {
        if (_isPlaying.value) {
            pause()
        } else {
            play()
        }
    }

    fun seekTo(positionMs: Long) {
        val clamped = positionMs.coerceIn(0L, _durationMs.value.coerceAtLeast(0L))
        _currentPositionMs.value = clamped
        try {
            mediaPlayer?.seekTo(clamped.toInt())
        } catch (e: Exception) {
            Log.e("AudioPlayerManager", "Seek failed: ${e.message}")
        }
    }

    fun stop() {
        try {
            stopProgressTracking()
            mediaPlayer?.stop()
            mediaPlayer?.release()
            mediaPlayer = null
            _isPlaying.value = false
            _currentPositionMs.value = 0L
        } catch (e: Exception) {
            Log.e("AudioPlayerManager", "Stop failed: ${e.message}")
        }
    }

    private fun startProgressTracking() {
        progressJob?.cancel()
        progressJob = coroutineScope.launch(Dispatchers.Main) {
            while (isActive && _isPlaying.value) {
                mediaPlayer?.let { player ->
                    try {
                        if (player.isPlaying) {
                            _currentPositionMs.value = player.currentPosition.toLong()
                        }
                    } catch (e: Exception) {
                        // ignore player state transitions
                    }
                }
                delay(16L) // ~60fps for silky smooth active word animation transitions
            }
        }
    }

    private fun stopProgressTracking() {
        progressJob?.cancel()
        progressJob = null
    }

    fun release() {
        stop()
    }
}
