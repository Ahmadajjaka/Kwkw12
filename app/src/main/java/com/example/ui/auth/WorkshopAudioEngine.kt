package com.example.ui.auth

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

/**
 * Lightweight zero-asset procedural audio synthesizer for subtle workshop UI feedback:
 * 1) Crisp metallic click / ring when engaging the 3D screwdriver.
 * 2) Spatial time-travel whoosh during the 1.8s 3D warp tunnel.
 * Respects user mute preference cleanly and runs audio buffer synthesis off the UI thread.
 */
class WorkshopAudioEngine(
    private val scope: CoroutineScope
) {
    @Volatile
    var isMuted: Boolean = false

    fun playMetallicClick() {
        if (isMuted) return
        scope.launch(Dispatchers.IO) {
            runCatching {
                val sampleRate = 22050
                val durationSec = 0.16
                val count = (sampleRate * durationSec).toInt()
                val samples = ShortArray(count)
                for (i in 0 until count) {
                    val t = i.toDouble() / sampleRate
                    val env = exp(-t * 28.0)
                    val strikeEnv = exp(-t * 140.0)
                    // Metallic ring harmonics + crisp initial strike
                    val tone = 0.45 * sin(2.0 * PI * 1980.0 * t) +
                        0.32 * sin(2.0 * PI * 3240.0 * t) +
                        0.23 * sin(2.0 * PI * 4890.0 * t)
                    val clickTransient = if (i < 160) (Random.nextDouble() * 2.0 - 1.0) * 0.55 * strikeEnv else 0.0
                    val mixed = ((tone * env) + clickTransient) * 0.55
                    samples[i] = (mixed.coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()
                }
                playPcmMono16(sampleRate, samples)
            }
        }
    }

    fun playTimeTravelWhoosh() {
        if (isMuted) return
        scope.launch(Dispatchers.IO) {
            runCatching {
                val sampleRate = 22050
                val durationSec = 1.45
                val count = (sampleRate * durationSec).toInt()
                val samples = ShortArray(count)
                var lpState = 0.0
                var phase = 0.0
                for (i in 0 until count) {
                    val u = i.toDouble() / count
                    // Bell envelope peaking slightly past midpoint
                    val env = sin(PI * u) * sin(PI * u)
                    val sweepFreq = 140.0 + 760.0 * sin(PI * u)
                    phase += (2.0 * PI * sweepFreq) / sampleRate
                    val subHarmonic = sin(phase) * 0.35 + sin(phase * 0.5) * 0.25

                    // Smooth filtered air rush
                    val white = Random.nextDouble() * 2.0 - 1.0
                    val cutoffAlpha = (0.04 + 0.22 * sin(PI * u)).coerceIn(0.02, 0.35)
                    lpState += cutoffAlpha * (white - lpState)

                    val mixed = (lpState * 0.65 + subHarmonic * 0.35) * env * 0.48
                    samples[i] = (mixed.coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()
                }
                playPcmMono16(sampleRate, samples)
            }
        }
    }

    private suspend fun playPcmMono16(sampleRate: Int, samples: ShortArray) {
        val byteCount = samples.size * 2
        val minBuf = AudioTrack.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        ).coerceAtLeast(byteCount)

        val track = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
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
            .setTransferMode(AudioTrack.MODE_STATIC)
            .build()

        try {
            track.write(samples, 0, samples.size)
            track.play()
            val sleepMs = ((samples.size.toDouble() / sampleRate) * 1000.0).toLong() + 40L
            kotlinx.coroutines.delay(sleepMs)
        } finally {
            runCatching { track.stop() }
            runCatching { track.release() }
        }
    }
}
