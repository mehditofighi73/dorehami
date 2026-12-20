package com.example.core

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import com.example.data.SoundPattern
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

/**
 * Pure procedural Web-Audio-style sound synthesizer using PCM AudioTrack + Haptics.
 * Zero external audio files required.
 */
class SoundEngine(context: Context) {
    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val playbackMutex = Mutex()
    private val playbackLock = Any()

    @Volatile
    private var released = false
    private var playbackJob: Job? = null

    @Volatile
    var soundEnabled: Boolean = true

    @Volatile
    var vibrationEnabled: Boolean = true

    private val vibrator: Vibrator? = run {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val manager = appContext.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            manager?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            appContext.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
    }

    private fun playSamples(samples: ShortArray, sampleRate: Int = 22050) {
        if (!soundEnabled || released) return
        synchronized(playbackLock) {
            if (released) return
            // A new effect replaces the previous one; the mutex ensures the old
            // AudioTrack is released before another track is created.
            playbackJob?.cancel()
            playbackJob = scope.launch {
                playbackMutex.withLock {
                    if (!soundEnabled || released) return@withLock
                    var track: AudioTrack? = null
                    try {
                        val bufferBytes = samples.size * 2
                        track = AudioTrack.Builder()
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
                            .setTransferMode(AudioTrack.MODE_STATIC)
                            .setBufferSizeInBytes(bufferBytes)
                            .build()
                        if (track.state != AudioTrack.STATE_INITIALIZED) return@withLock
                        track.write(samples, 0, samples.size)
                        track.play()
                        val durationMs = (samples.size * 1000L) / sampleRate + 80L
                        kotlinx.coroutines.delay(durationMs)
                    } catch (_: Exception) {
                        // Audio is best-effort on muted or headless devices.
                    } finally {
                        runCatching { track?.stop() }
                        runCatching { track?.release() }
                    }
                }
            }
        }
    }

    /** Stop active playback and release all audio resources when the owner is cleared. */
    fun release() {
        synchronized(playbackLock) {
            if (released) return
            released = true
            playbackJob?.cancel()
            playbackJob = null
            scope.cancel()
        }
    }

    /** Boiling Persian samovar / kettle whistle with rising pitch and gentle steam hiss. */
    fun playKettleWhistle() {
        vibrateStrong()
        val sr = 22050
        val dur = 1.15
        val count = (sr * dur).toInt()
        val out = ShortArray(count)
        var phase = 0.0
        for (i in 0 until count) {
            val t = i.toDouble() / sr
            val env = when {
                t < 0.12 -> t / 0.12
                t > dur - 0.22 -> ((dur - t) / 0.22).coerceIn(0.0, 1.0)
                else -> 1.0
            }
            val freq = 1480.0 + 480.0 * (1.0 - exp(-t * 4.5)) + sin(2 * PI * 6.5 * t) * 28.0
            phase += 2 * PI * freq / sr
            val whistle = sin(phase) * 0.55 + sin(phase * 2.0) * 0.12
            val steam = (Random.nextDouble(-1.0, 1.0)) * 0.16 * env
            val sample = (whistle * env + steam).coerceIn(-1.0, 1.0)
            out[i] = (sample * Short.MAX_VALUE * 0.65).toInt().toShort()
        }
        playSamples(out, sr)
    }

    /** Warm Iranian tombak drum pattern: low resonant "tom" + crisp "bak". */
    fun playTombak() {
        vibrateLight()
        val sr = 22050
        val dur = 0.28
        val count = (sr * dur).toInt()
        val out = ShortArray(count)
        for (i in 0 until count) {
            val t = i.toDouble() / sr
            val tomFreq = 140.0 * exp(-t * 9.0) + 68.0
            val tom = sin(2 * PI * tomFreq * t) * exp(-t * 14.0) * 0.85
            val bakEnv = exp(-t * 55.0)
            val bak = (sin(2 * PI * 420.0 * t) * 0.35 + Random.nextDouble(-1.0, 1.0) * 0.45) * bakEnv
            val sample = (tom + bak).coerceIn(-1.0, 1.0)
            out[i] = (sample * Short.MAX_VALUE * 0.72).toInt().toShort()
        }
        playSamples(out, sr)
    }

    /** Playful celebratory crowd applause synthesized via staggered filtered noise bursts. */
    fun playApplause() {
        vibrateMedium()
        val sr = 22050
        val dur = 1.05
        val count = (sr * dur).toInt()
        val out = ShortArray(count)
        val claps = List(18) { Random.nextDouble(0.0, 0.85) }
        for (i in 0 until count) {
            val t = i.toDouble() / sr
            var sum = 0.0
            for (c in claps) {
                val dt = t - c
                if (dt >= 0.0 && dt < 0.075) {
                    val env = exp(-dt * 65.0)
                    sum += Random.nextDouble(-1.0, 1.0) * env * 0.28
                }
            }
            val fadeOut = if (t > 0.78) ((dur - t) / 0.27).coerceIn(0.0, 1.0) else 1.0
            val sample = (sum * fadeOut).coerceIn(-1.0, 1.0)
            out[i] = (sample * Short.MAX_VALUE * 0.75).toInt().toShort()
        }
        playSamples(out, sr)
    }

    /** Crisp wooden clock tick for countdown & spinning wheel detents. */
    fun playTick() {
        vibrateLight()
        val sr = 22050
        val count = (sr * 0.045).toInt()
        val out = ShortArray(count)
        for (i in 0 until count) {
            val t = i.toDouble() / sr
            val env = exp(-t * 110.0)
            val s = sin(2 * PI * 920.0 * t) * env * 0.5
            out[i] = (s * Short.MAX_VALUE).toInt().toShort()
        }
        playSamples(out, sr)
    }

    /** Friendly playful buzz when time runs out or invalid claim. */
    fun playBuzz() {
        vibrateStrong()
        val sr = 22050
        val dur = 0.34
        val count = (sr * dur).toInt()
        val out = ShortArray(count)
        for (i in 0 until count) {
            val t = i.toDouble() / sr
            val env = exp(-t * 6.5)
            val raw = sin(2 * PI * 195.0 * t) + 0.5 * sin(2 * PI * 260.0 * t)
            val clipped = raw.coerceIn(-1.0, 1.0) * env * 0.55
            out[i] = (clipped * Short.MAX_VALUE).toInt().toShort()
        }
        playSamples(out, sr)
    }

    /** Warm celebratory Persian-inspired ascending chime triad. */
    fun playWin() {
        vibrateMedium()
        val sr = 22050
        val notes = doubleArrayOf(523.25, 659.25, 783.99, 1046.5)
        val noteLen = 0.13
        val count = (sr * (notes.size * noteLen + 0.18)).toInt()
        val out = ShortArray(count)
        for (i in 0 until count) {
            val t = i.toDouble() / sr
            var sum = 0.0
            notes.forEachIndexed { idx, freq ->
                val dt = t - idx * noteLen
                if (dt >= 0.0) {
                    val env = exp(-dt * 7.5)
                    sum += sin(2 * PI * freq * dt) * env * 0.35
                }
            }
            out[i] = (sum.coerceIn(-1.0, 1.0) * Short.MAX_VALUE * 0.8).toInt().toShort()
        }
        playSamples(out, sr)
    }

    fun playQuizPattern(pattern: SoundPattern) {
        val sr = 22050
        val beepDuration = if (pattern.longBeep) 0.62 else 0.16
        val gapDuration = 0.14
        val totalDuration = pattern.beepCount * beepDuration + (pattern.beepCount - 1) * gapDuration
        val out = ShortArray((sr * totalDuration).toInt())
        val beepSamples = (sr * beepDuration).toInt()
        val gapSamples = (sr * gapDuration).toInt()
        repeat(pattern.beepCount) { beep ->
            val start = beep * (beepSamples + gapSamples)
            for (i in 0 until beepSamples) {
                val t = i.toDouble() / sr
                val envelope = minOf(1.0, i / (sr * 0.012), (beepSamples - i) / (sr * 0.02))
                val sample = sin(2 * PI * 760.0 * t) * envelope * 0.52
                out[start + i] = (sample * Short.MAX_VALUE).toInt().toShort()
            }
        }
        playSamples(out, sr)
    }

    fun vibrateLight() = vibrate(22L, 90)
    fun vibrateMedium() = vibrate(55L, 160)
    fun vibrateStrong() = vibrate(140L, 255)

    private fun vibrate(ms: Long, amplitude: Int) {
        if (!vibrationEnabled) return
        try {
            val v = vibrator ?: return
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                v.vibrate(VibrationEffect.createOneShot(ms, amplitude))
            } else {
                @Suppress("DEPRECATION")
                v.vibrate(ms)
            }
        } catch (_: Exception) {
        }
    }
}
