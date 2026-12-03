package com.wooya.mobile.data.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.os.Build
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.io.File
import kotlin.math.PI
import kotlin.math.sin

class LigoAudioEngine(private val context: Context) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private var mediaRecorder: MediaRecorder? = null
    private var mediaPlayer: MediaPlayer? = null
    private var recordingFile: File? = null
    private var recordStartMs: Long = 0L

    private var musicJob: Job? = null
    private var audioTrack: AudioTrack? = null

    fun startVoiceBioRecording(): Boolean {
        return try {
            stopVoiceBioRecording(discard = true)
            val file = File(context.filesDir, "voice_bio_intro.m4a")
            recordingFile = file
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
                setAudioEncodingBitRate(64000)
                setAudioSamplingRate(22050)
                setOutputFile(file.absolutePath)
                prepare()
                start()
            }
            mediaRecorder = recorder
            recordStartMs = System.currentTimeMillis()
            true
        } catch (_: Exception) {
            mediaRecorder = null
            false
        }
    }

    fun stopVoiceBioRecording(discard: Boolean = false): Pair<String, Int>? {
        val elapsedSec = ((System.currentTimeMillis() - recordStartMs) / 1000L).toInt().coerceAtLeast(1)
        return try {
            mediaRecorder?.apply {
                stop()
                reset()
                release()
            }
            mediaRecorder = null
            val path = recordingFile?.takeIf { !discard && it.exists() && it.length() > 0 }?.absolutePath
            if (discard) recordingFile?.delete()
            path?.let { it to elapsedSec }
        } catch (_: Exception) {
            mediaRecorder?.release()
            mediaRecorder = null
            null
        }
    }

    fun playVoiceBio(path: String, onCompleted: () -> Unit): Boolean {
        return try {
            stopVoiceBioPlayback()
            val file = File(path)
            if (!file.exists()) return false
            val player = MediaPlayer().apply {
                setDataSource(file.absolutePath)
                setOnCompletionListener {
                    stopVoiceBioPlayback()
                    onCompleted()
                }
                prepare()
                start()
            }
            mediaPlayer = player
            true
        } catch (_: Exception) {
            false
        }
    }

    fun stopVoiceBioPlayback() {
        try {
            mediaPlayer?.stop()
            mediaPlayer?.release()
        } catch (_: Exception) {
        } finally {
            mediaPlayer = null
        }
    }

    fun startMusicLoop(baseFreqHz: Int) {
        stopMusic()
        musicJob = scope.launch {
            try {
                val sampleRate = 16000
                val bufferSamples = sampleRate / 2
                val minBuf = AudioTrack.getMinBufferSize(
                    sampleRate,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT
                ).coerceAtLeast(bufferSamples * 2)

                val track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(minBuf)
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()

                audioTrack = track
                track.play()

                val pcm = ShortArray(bufferSamples)
                val notes = doubleArrayOf(1.0, 1.25, 1.5, 1.125)
                var step = 0
                while (isActive) {
                    val freq = baseFreqHz * notes[step % notes.size]
                    for (i in pcm.indices) {
                        val t = i.toDouble() / sampleRate
                        val envelope = (1.0 - (i.toDouble() / pcm.size) * 0.45)
                        val wave = sin(2.0 * PI * freq * t) * 0.14 * envelope
                        pcm[i] = (wave * Short.MAX_VALUE).toInt().toShort()
                    }
                    track.write(pcm, 0, pcm.size)
                    step++
                }
            } catch (_: Exception) {
            }
        }
    }

    fun stopMusic() {
        musicJob?.cancel()
        musicJob = null
        try {
            audioTrack?.stop()
            audioTrack?.release()
        } catch (_: Exception) {
        } finally {
            audioTrack = null
        }
    }
}
