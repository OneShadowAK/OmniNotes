package com.example.domain.service

import android.content.Context
import android.media.MediaPlayer
import android.net.Uri
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.io.File

class AudioPlayerHelper(private val scope: CoroutineScope) {
    private var mediaPlayer: MediaPlayer? = null
    private var progressJob: Job? = null

    private var currentUri: String? = null
    private var isPlaying = false
    private var isPaused = false

    fun play(
        context: Context,
        uriString: String,
        onProgress: (currentMs: Int, totalMs: Int) -> Unit,
        onCompletion: () -> Unit
    ) {
        if (currentUri == uriString && isPaused && mediaPlayer != null) {
            mediaPlayer?.start()
            isPlaying = true
            isPaused = false
            startProgressTracking(onProgress, onCompletion)
            return
        }

        stop()

        try {
            val player = MediaPlayer()
            if (uriString.startsWith("/")) {
                val file = File(uriString)
                if (!file.exists()) {
                    Log.e("AudioPlayerHelper", "Audio file does not exist: $uriString")
                    onCompletion()
                    return
                }
                player.setDataSource(file.absolutePath)
            } else {
                player.setDataSource(context, Uri.parse(uriString))
            }

            player.prepare()
            player.setOnCompletionListener {
                isPlaying = false
                isPaused = false
                progressJob?.cancel()
                onProgress(player.duration, player.duration)
                onCompletion()
            }

            player.start()
            mediaPlayer = player
            currentUri = uriString
            isPlaying = true
            isPaused = false

            startProgressTracking(onProgress, onCompletion)
        } catch (e: Exception) {
            Log.e("AudioPlayerHelper", "Failed to play audio: ${e.message}", e)
            stop()
            onCompletion()
        }
    }

    fun pause() {
        if (isPlaying && mediaPlayer != null) {
            try {
                mediaPlayer?.pause()
                isPlaying = false
                isPaused = true
                progressJob?.cancel()
            } catch (e: Exception) {
                Log.e("AudioPlayerHelper", "Error pausing playback", e)
            }
        }
    }

    fun seekTo(positionMs: Int) {
        try {
            mediaPlayer?.seekTo(positionMs)
        } catch (e: Exception) {
            Log.e("AudioPlayerHelper", "Error seeking playback", e)
        }
    }

    fun stop() {
        progressJob?.cancel()
        progressJob = null
        try {
            mediaPlayer?.apply {
                if (isPlaying) {
                    stop()
                }
                reset()
                release()
            }
        } catch (e: Exception) {
            Log.e("AudioPlayerHelper", "Error releasing MediaPlayer", e)
        } finally {
            mediaPlayer = null
            currentUri = null
            isPlaying = false
            isPaused = false
        }
    }

    fun isCurrentlyPlaying(uriString: String): Boolean {
        return isPlaying && currentUri == uriString
    }

    fun isCurrentlyPaused(uriString: String): Boolean {
        return isPaused && currentUri == uriString
    }

    private fun startProgressTracking(
        onProgress: (currentMs: Int, totalMs: Int) -> Unit,
        onCompletion: () -> Unit
    ) {
        progressJob?.cancel()
        progressJob = scope.launch(Dispatchers.Main) {
            while (isActive && isPlaying && mediaPlayer != null) {
                try {
                    val current = mediaPlayer?.currentPosition ?: 0
                    val total = mediaPlayer?.duration ?: 1
                    onProgress(current, total)
                } catch (e: Exception) {
                    break
                }
                delay(100)
            }
        }
    }
}
