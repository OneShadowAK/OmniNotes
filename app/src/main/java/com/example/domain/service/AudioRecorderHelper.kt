package com.example.domain.service

import android.content.Context
import android.media.MediaRecorder
import android.os.Build
import android.util.Log
import java.io.File
import java.io.IOException

class AudioRecorderHelper {
    private var mediaRecorder: MediaRecorder? = null
    private var currentOutputFile: File? = null
    private var isRecording = false
    private var isPaused = false
    private var startTimeMs = 0L
    private var pausedDurationMs = 0L
    private var pauseStartTimeMs = 0L

    val recordingState: Boolean get() = isRecording
    val pausedState: Boolean get() = isPaused

    fun startRecording(context: Context, noteId: String): Result<File> {
        if (isRecording) {
            stopRecording()
        }

        val outputDir = File(context.filesDir, "voice_notes").apply {
            if (!exists()) mkdirs()
        }
        val outputFile = File(outputDir, "voice_${noteId}_${System.currentTimeMillis()}.m4a")

        return try {
            val recorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                MediaRecorder(context)
            } else {
                @Suppress("DEPRECATION")
                MediaRecorder()
            }

            recorder.apply {
                setAudioSource(MediaRecorder.AudioSource.MIC)
                setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                setAudioEncodingBitRate(128000)
                setAudioSamplingRate(44100)
                setOutputFile(outputFile.absolutePath)
                prepare()
                start()
            }

            mediaRecorder = recorder
            currentOutputFile = outputFile
            isRecording = true
            isPaused = false
            startTimeMs = System.currentTimeMillis()
            pausedDurationMs = 0L
            pauseStartTimeMs = 0L

            Result.success(outputFile)
        } catch (e: Exception) {
            Log.e("AudioRecorderHelper", "Failed to start recording: ${e.message}", e)
            cleanup()
            Result.failure(e)
        }
    }

    fun pauseRecording(): Boolean {
        if (!isRecording || isPaused) return false
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                mediaRecorder?.pause()
                isPaused = true
                pauseStartTimeMs = System.currentTimeMillis()
                true
            } else {
                false
            }
        } catch (e: Exception) {
            Log.e("AudioRecorderHelper", "Failed to pause recording", e)
            false
        }
    }

    fun resumeRecording(): Boolean {
        if (!isRecording || !isPaused) return false
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                mediaRecorder?.resume()
                isPaused = false
                pausedDurationMs += (System.currentTimeMillis() - pauseStartTimeMs)
                pauseStartTimeMs = 0L
                true
            } else {
                false
            }
        } catch (e: Exception) {
            Log.e("AudioRecorderHelper", "Failed to resume recording", e)
            false
        }
    }

    fun stopRecording(): File? {
        if (!isRecording) return null
        val file = currentOutputFile
        try {
            mediaRecorder?.apply {
                stop()
                reset()
                release()
            }
        } catch (e: Exception) {
            Log.e("AudioRecorderHelper", "Error stopping recorder", e)
        } finally {
            mediaRecorder = null
            isRecording = false
            isPaused = false
        }
        return file
    }

    fun cancelRecording() {
        val file = currentOutputFile
        try {
            mediaRecorder?.apply {
                stop()
                reset()
                release()
            }
        } catch (e: Exception) {
            Log.e("AudioRecorderHelper", "Error cancelling recorder", e)
        } finally {
            cleanup()
            file?.let {
                if (it.exists()) it.delete()
            }
        }
    }

    fun getCurrentDurationMs(): Long {
        if (!isRecording) return 0L
        val now = System.currentTimeMillis()
        val currentPauseDuration = if (isPaused) (now - pauseStartTimeMs) else 0L
        return (now - startTimeMs) - (pausedDurationMs + currentPauseDuration)
    }

    fun getMaxAmplitude(): Int {
        return try {
            if (isRecording && !isPaused) {
                mediaRecorder?.maxAmplitude ?: 0
            } else 0
        } catch (e: Exception) {
            0
        }
    }

    private fun cleanup() {
        mediaRecorder = null
        currentOutputFile = null
        isRecording = false
        isPaused = false
    }
}
