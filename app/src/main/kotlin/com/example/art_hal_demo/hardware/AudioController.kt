package com.example.art_hal_demo.hardware

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import androidx.annotation.RequiresPermission
import androidx.core.app.ActivityCompat
import com.example.art_hal_demo.R
import com.example.art_hal_demo.interfaces.RecordingHardware
import kotlin.concurrent.thread
import kotlin.math.log10
import kotlin.math.sqrt

class AudioController(private val context: Context) : RecordingHardware {

    @Volatile private var isCurrentlyRecording = false
    private var audioRecord: AudioRecord? = null

    @RequiresPermission(Manifest.permission.RECORD_AUDIO)
    override fun startRecording(onDataReceived: (String) -> Unit, onResult: (String) -> Unit) {
        if (isCurrentlyRecording) return

        if (!hasAudioPermission()) {
            return onResult(context.getString(R.string.audio_recording_permission_required))
        }

        val bufferSize = calculateOptimalBufferSize()
        audioRecord = createAudioRecord(bufferSize)

        startAudioRecording(onResult)
        startAudioProcessingThread(bufferSize, onDataReceived)
    }

    override fun stopRecording(onResult: (String) -> Unit) {
        isCurrentlyRecording = false
        releaseAudioRecord()
        onResult(context.getString(R.string.audio_stop_flow))
    }

    override fun isRecording(): Boolean = isCurrentlyRecording

    override fun isAvailable(): Boolean = true

    private fun hasAudioPermission(): Boolean {
        return ActivityCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
    }

    private fun calculateOptimalBufferSize(): Int {
        return AudioRecord.getMinBufferSize(SAMPLE_RATE, CHANNEL_CONFIG, AUDIO_FORMAT)
            .coerceAtLeast(MIN_BUFFER_SIZE)
    }

    private fun createAudioRecord(bufferSize: Int): AudioRecord? {
        return try {
            AudioRecord(
                MediaRecorder.AudioSource.MIC,
                SAMPLE_RATE,
                CHANNEL_CONFIG,
                AUDIO_FORMAT,
                bufferSize
            )
        } catch (e: SecurityException) {
            // Permission was revoked after check - return null to handle gracefully
            null
        }
    }

    private fun startAudioRecording(onResult: (String) -> Unit) {
        audioRecord?.startRecording()
        isCurrentlyRecording = true
        onResult(context.getString(R.string.audio_hal_flow))
    }

    private fun startAudioProcessingThread(bufferSize: Int, onAudioLevel: (String) -> Unit) {
        thread {
            val buffer = ShortArray(bufferSize / 2)
            while (isCurrentlyRecording) {
                processAudioSample(buffer, onAudioLevel)
            }
        }
    }

    private fun processAudioSample(buffer: ShortArray, onAudioLevel: (String) -> Unit) {
        val samplesRead = audioRecord?.read(buffer, 0, buffer.size) ?: 0
        if (samplesRead > 0) {
            val audioLevel = calculateAudioLevel(buffer, samplesRead)
            val formattedLevel = context.getString(R.string.audio_rms_format, audioLevel)
            onAudioLevel(formattedLevel)
        }
    }

    private fun calculateAudioLevel(buffer: ShortArray, samplesRead: Int): Double {
        val rms = calculateRootMeanSquare(buffer, samplesRead)
        return convertToDecibels(rms)
    }

    private fun calculateRootMeanSquare(buffer: ShortArray, samplesRead: Int): Double {
        return sqrt(
            buffer.take(samplesRead)
                .map { it * it.toDouble() }
                .average()
        )
    }

    private fun convertToDecibels(rms: Double): Double {
        val normalizedRms = (rms / Short.MAX_VALUE).coerceAtLeast(SILENCE_THRESHOLD)
        return 20 * log10(normalizedRms)
    }

    private fun releaseAudioRecord() {
        audioRecord?.apply {
            stop()
            release()
        }
        audioRecord = null
    }

    companion object {
        private const val SAMPLE_RATE = 44100
        private const val CHANNEL_CONFIG = AudioFormat.CHANNEL_IN_MONO
        private const val AUDIO_FORMAT = AudioFormat.ENCODING_PCM_16BIT
        private const val MIN_BUFFER_SIZE = 4096
        private const val SILENCE_THRESHOLD = 1e-6
    }
}
