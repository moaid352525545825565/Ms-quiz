package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

class QuizSoundEffects(private val context: Context) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    private enum class WaveType { SINE, TRIANGLE, SQUARE, SAW }

    private data class Note(
        val freq: Double,
        val startSec: Double,
        val durationSec: Double,
        val volume: Double,
        val wave: WaveType
    )

    fun playLevelSuccess(level: Int) {
        val safeLevel = level.coerceIn(1, 4)
        scope.launch {
            val notes = when (safeLevel) {
                1 -> listOf(Note(880.0, 0.0, 0.15, 0.16, WaveType.SINE))
                2 -> listOf(
                    Note(660.0, 0.0, 0.15, 0.25, WaveType.SINE),
                    Note(880.0, 0.15, 0.20, 0.25, WaveType.SINE)
                )
                3 -> listOf(
                    Note(523.0, 0.0, 0.18, 0.35, WaveType.TRIANGLE),
                    Note(659.0, 0.18, 0.18, 0.35, WaveType.TRIANGLE),
                    Note(784.0, 0.36, 0.30, 0.35, WaveType.TRIANGLE)
                )
                else -> listOf(
                    Note(523.0, 0.0, 0.20, 0.45, WaveType.SQUARE),
                    Note(523.0 / 2, 0.0, 0.20, 0.27, WaveType.SAW),
                    Note(659.0, 0.20, 0.20, 0.45, WaveType.SQUARE),
                    Note(659.0 / 2, 0.20, 0.20, 0.27, WaveType.SAW),
                    Note(784.0, 0.40, 0.20, 0.45, WaveType.SQUARE),
                    Note(784.0 / 2, 0.40, 0.20, 0.27, WaveType.SAW),
                    Note(1047.0, 0.60, 0.25, 0.45, WaveType.SQUARE),
                    Note(1047.0 / 2, 0.60, 0.25, 0.27, WaveType.SAW),
                    Note(784.0, 0.85, 0.20, 0.45, WaveType.SQUARE),
                    Note(784.0 / 2, 0.85, 0.20, 0.27, WaveType.SAW),
                    Note(1047.0, 1.05, 0.20, 0.45, WaveType.SQUARE),
                    Note(1047.0 / 2, 1.05, 0.20, 0.27, WaveType.SAW),
                    Note(1319.0, 1.25, 0.70, 0.45, WaveType.SQUARE),
                    Note(1319.0 / 2, 1.25, 0.70, 0.27, WaveType.SAW)
                )
            }
            playNotes(notes)
        }
        vibrateForLevel(safeLevel)
    }

    fun playSpeedBonusChime() {
        scope.launch {
            playNotes(listOf(Note(1568.0, 0.10, 0.25, 0.32, WaveType.TRIANGLE)))
        }
    }

    private fun sampleWave(phase: Double, wave: WaveType): Double {
        val p = phase - phase.toInt()
        return when (wave) {
            WaveType.SINE -> sin(2.0 * PI * p)
            WaveType.SQUARE -> if (p < 0.5) 1.0 else -1.0
            WaveType.SAW -> 2.0 * p - 1.0
            WaveType.TRIANGLE -> 4.0 * kotlin.math.abs(p - 0.5) - 1.0
        }
    }

    private fun playNotes(notes: List<Note>) {
        if (notes.isEmpty()) return
        val sampleRate = 22050
        val totalSec = notes.maxOf { it.startSec + it.durationSec } + 0.05
        val totalSamples = (totalSec * sampleRate).toInt().coerceAtLeast(1)
        val pcm = ShortArray(totalSamples)

        for (i in 0 until totalSamples) {
            val t = i.toDouble() / sampleRate
            var mix = 0.0
            for (n in notes) {
                if (t >= n.startSec && t <= n.startSec + n.durationSec) {
                    val localT = t - n.startSec
                    val attack = (localT / 0.02).coerceIn(0.0, 1.0)
                    val decay = exp(-3.8 * (localT / n.durationSec))
                    val env = attack * decay * n.volume
                    mix += sampleWave(localT * n.freq, n.wave) * env
                }
            }
            val clamped = (mix.coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt()
            pcm[i] = clamped.toShort()
        }

        try {
            val bufferBytes = pcm.size * 2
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
                .setBufferSizeInBytes(bufferBytes)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()

            track.write(pcm, 0, pcm.size)
            track.play()
            Thread.sleep((totalSec * 1000).toLong() + 80L)
            track.stop()
            track.release()
        } catch (_: Throwable) {
            // Audio hardware might not be available in headless/test environments
        }
    }

    private fun vibrateForLevel(level: Int) {
        if (level < 3) return
        try {
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                vm?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            } ?: return

            if (!vibrator.hasVibrator()) return
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                if (level == 3) {
                    vibrator.vibrate(VibrationEffect.createOneShot(150L, VibrationEffect.DEFAULT_AMPLITUDE))
                } else {
                    vibrator.vibrate(
                        VibrationEffect.createWaveform(longArrayOf(0, 350, 80, 350, 80, 600), -1)
                    )
                }
            } else {
                @Suppress("DEPRECATION")
                if (level == 3) vibrator.vibrate(150L)
                else vibrator.vibrate(longArrayOf(0, 350, 80, 350, 80, 600), -1)
            }
        } catch (_: Throwable) {
        }
    }
}
