package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

enum class SoundCue {
    PLACE_CORRECT,
    PLACE_WRONG,
    PIPE_CONNECT,
    PHASE_UNLOCK,
    VICTORY,
    TIMEOUT,
    TICK_URGENT,
    SELECT
}

/**
 * Zero-asset synthesized PCM audio cue player using [AudioTrack].
 * Produces clean, crisp industrial chime feedback without bundling large audio files.
 */
class SoundEffectsPlayer {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val sampleRate = 22050

    fun play(cue: SoundCue, enabled: Boolean) {
        if (!enabled) return
        scope.launch {
            runCatching {
                val pcm = when (cue) {
                    SoundCue.SELECT -> tone(660.0, 45, 0.14f)
                    SoundCue.PLACE_CORRECT -> sequence(
                        listOf(523.25 to 75, 659.25 to 75, 783.99 to 130),
                        0.26f
                    )
                    SoundCue.PIPE_CONNECT -> sequence(
                        listOf(587.33 to 65, 880.0 to 120),
                        0.24f
                    )
                    SoundCue.PLACE_WRONG -> sequence(
                        listOf(220.0 to 95, 165.0 to 150),
                        0.24f
                    )
                    SoundCue.PHASE_UNLOCK -> sequence(
                        listOf(523.25 to 80, 659.25 to 80, 783.99 to 80, 1046.5 to 220),
                        0.28f
                    )
                    SoundCue.VICTORY -> sequence(
                        listOf(523.25 to 90, 659.25 to 90, 783.99 to 90, 1046.5 to 120, 1318.5 to 280),
                        0.30f
                    )
                    SoundCue.TIMEOUT -> sequence(
                        listOf(392.0 to 140, 349.23 to 140, 293.66 to 280),
                        0.24f
                    )
                    SoundCue.TICK_URGENT -> tone(980.0, 40, 0.12f)
                }
                playPcm(pcm)
            }
        }
    }

    private fun tone(freqHz: Double, durationMs: Int, gain: Float): ShortArray {
        val count = (sampleRate * durationMs) / 1000
        val out = ShortArray(count)
        val attackSamples = (count * 0.08).toInt().coerceAtLeast(1)
        for (i in 0 until count) {
            val t = i.toDouble() / sampleRate
            val env = if (i < attackSamples) {
                i.toDouble() / attackSamples
            } else {
                exp(-4.8 * (i - attackSamples).toDouble() / (count - attackSamples).coerceAtLeast(1))
            }
            val wave = sin(2.0 * PI * freqHz * t) + 0.18 * sin(4.0 * PI * freqHz * t)
            out[i] = (wave * env * gain * Short.MAX_VALUE).toInt().coerceIn(
                Short.MIN_VALUE.toInt(),
                Short.MAX_VALUE.toInt()
            ).toShort()
        }
        return out
    }

    private fun sequence(notes: List<Pair<Double, Int>>, gain: Float): ShortArray {
        val parts = notes.map { (f, ms) -> tone(f, ms, gain) }
        val total = parts.sumOf { it.size }
        val out = ShortArray(total)
        var offset = 0
        for (p in parts) {
            p.copyInto(out, offset)
            offset += p.size
        }
        return out
    }

    private fun playPcm(samples: ShortArray) {
        val byteLen = samples.size * 2
        val minBuf = AudioTrack.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        )
        if (minBuf <= 0) return
        val track = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_GAME)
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
            .setBufferSizeInBytes(maxOf(byteLen, minBuf))
            .setTransferMode(AudioTrack.MODE_STATIC)
            .build()
        try {
            track.write(samples, 0, samples.size)
            track.play()
            val durationMs = (samples.size * 1000L) / sampleRate + 60L
            Thread.sleep(durationMs)
        } finally {
            runCatching {
                track.stop()
                track.release()
            }
        }
    }

    fun release() {
        scope.cancel()
    }
}
