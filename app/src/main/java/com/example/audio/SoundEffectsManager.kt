package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import com.example.model.AttackEffectKind
import com.example.model.ElementType
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.tanh
import kotlin.random.Random

object SoundPrefs {
    private const val PREFS = "apex_sound_prefs"
    private const val KEY_ENABLED = "sound_enabled"

    fun isEnabled(context: Context): Boolean =
        context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getBoolean(KEY_ENABLED, true)

    fun setEnabled(context: Context, enabled: Boolean) {
        context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_ENABLED, enabled)
            .apply()
    }
}

private data class SynthNote(
    val startMs: Int,
    val durationMs: Int,
    val freqHz: Double,
    val volume: Double = 0.28,
    val harmonicMix: Double = 0.35,
    val shimmerMix: Double = 0.16
)

object SoundEffectsManager {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private const val SAMPLE_RATE = 44100

    @Volatile
    var enabled: Boolean = true

    @Volatile
    private var lastFootstepMs: Long = 0L

    fun init(context: Context) {
        enabled = SoundPrefs.isEnabled(context)
    }

    fun setSoundEnabled(context: Context, value: Boolean) {
        enabled = value
        SoundPrefs.setEnabled(context, value)
        if (value) playTap()
    }

    fun playTap() {
        playPolySynth(
            totalMs = 90,
            notes = listOf(
                SynthNote(startMs = 0, durationMs = 70, freqHz = 987.77, volume = 0.18, harmonicMix = 0.25, shimmerMix = 0.20),
                SynthNote(startMs = 12, durationMs = 75, freqHz = 1479.98, volume = 0.12, harmonicMix = 0.15, shimmerMix = 0.25)
            ),
            echoFeedback = 0.14
        )
    }

    fun playFootstep() {
        if (!enabled) return
        val now = System.currentTimeMillis()
        if (now - lastFootstepMs < 290L) return
        lastFootstepMs = now
        playImpactAndSweep(
            durationMs = 55,
            startFreq = 190.0,
            endFreq = 85.0,
            noiseAmount = 0.12,
            gain = 0.14
        )
    }

    fun playWildEncounter() {
        playPolySynth(
            totalMs = 460,
            notes = listOf(
                SynthNote(0, 140, 329.63, volume = 0.24, harmonicMix = 0.45, shimmerMix = 0.22),
                SynthNote(70, 150, 440.00, volume = 0.26, harmonicMix = 0.45, shimmerMix = 0.25),
                SynthNote(140, 180, 659.25, volume = 0.28, harmonicMix = 0.40, shimmerMix = 0.30),
                SynthNote(210, 240, 880.00, volume = 0.24, harmonicMix = 0.35, shimmerMix = 0.35)
            ),
            echoFeedback = 0.28
        )
    }

    fun playSummon() {
        playImpactAndSweep(
            durationMs = 170,
            startFreq = 135.0,
            endFreq = 58.0,
            noiseAmount = 0.16,
            gain = 0.26
        )
        playPolySynth(
            totalMs = 390,
            notes = listOf(
                SynthNote(0, 180, 261.63, volume = 0.22, harmonicMix = 0.45, shimmerMix = 0.18),
                SynthNote(55, 200, 329.63, volume = 0.24, harmonicMix = 0.40, shimmerMix = 0.22),
                SynthNote(110, 240, 392.00, volume = 0.26, harmonicMix = 0.40, shimmerMix = 0.28),
                SynthNote(165, 220, 523.25, volume = 0.24, harmonicMix = 0.32, shimmerMix = 0.32)
            ),
            echoFeedback = 0.26
        )
    }

    fun playAttack() {
        playImpactAndSweep(
            durationMs = 190,
            startFreq = 460.0,
            endFreq = 78.0,
            noiseAmount = 0.26,
            gain = 0.38
        )
    }

    fun playElementalAttack(element: ElementType, effectKind: AttackEffectKind) {
        when {
            element == ElementType.FEU || effectKind == AttackEffectKind.BURN_BLAST -> {
                playImpactAndSweep(
                    durationMs = 240,
                    startFreq = 520.0,
                    endFreq = 68.0,
                    noiseAmount = 0.38,
                    gain = 0.42
                )
            }
            element == ElementType.GLACE || effectKind == AttackEffectKind.FROST_BIND -> {
                playPolySynth(
                    totalMs = 280,
                    notes = listOf(
                        SynthNote(0, 140, 1174.66, volume = 0.24, harmonicMix = 0.35, shimmerMix = 0.42),
                        SynthNote(35, 160, 1567.98, volume = 0.22, harmonicMix = 0.30, shimmerMix = 0.45),
                        SynthNote(75, 190, 2093.00, volume = 0.18, harmonicMix = 0.20, shimmerMix = 0.40)
                    ),
                    echoFeedback = 0.30
                )
            }
            element == ElementType.TERRE || effectKind == AttackEffectKind.SHIELD_WALL || effectKind == AttackEffectKind.PIERCE_LANCE -> {
                playImpactAndSweep(
                    durationMs = 250,
                    startFreq = 240.0,
                    endFreq = 48.0,
                    noiseAmount = 0.30,
                    gain = 0.44
                )
                playPolySynth(
                    totalMs = 220,
                    notes = listOf(
                        SynthNote(0, 160, 220.0, volume = 0.24, harmonicMix = 0.55, shimmerMix = 0.18),
                        SynthNote(25, 180, 329.63, volume = 0.20, harmonicMix = 0.48, shimmerMix = 0.24)
                    ),
                    echoFeedback = 0.22
                )
            }
            else -> {
                // OMBRE / VOID_NOVA / LIFE_DRAIN
                playImpactAndSweep(
                    durationMs = 260,
                    startFreq = 680.0,
                    endFreq = 92.0,
                    noiseAmount = 0.24,
                    gain = 0.38
                )
                playPolySynth(
                    totalMs = 300,
                    notes = listOf(
                        SynthNote(20, 200, 311.13, volume = 0.22, harmonicMix = 0.45, shimmerMix = 0.30),
                        SynthNote(75, 210, 466.16, volume = 0.20, harmonicMix = 0.40, shimmerMix = 0.35)
                    ),
                    echoFeedback = 0.32
                )
            }
        }
    }

    fun playHeroPower() {
        playPolySynth(
            totalMs = 460,
            notes = listOf(
                SynthNote(0, 220, 392.00, volume = 0.22, harmonicMix = 0.42, shimmerMix = 0.24),
                SynthNote(50, 240, 523.25, volume = 0.24, harmonicMix = 0.40, shimmerMix = 0.28),
                SynthNote(100, 260, 659.25, volume = 0.24, harmonicMix = 0.38, shimmerMix = 0.32),
                SynthNote(155, 290, 783.99, volume = 0.26, harmonicMix = 0.34, shimmerMix = 0.36)
            ),
            echoFeedback = 0.30
        )
    }

    fun playEvolution() {
        playPolySynth(
            totalMs = 620,
            notes = listOf(
                SynthNote(0, 180, 440.00, volume = 0.22, harmonicMix = 0.40, shimmerMix = 0.26),
                SynthNote(80, 190, 554.37, volume = 0.24, harmonicMix = 0.40, shimmerMix = 0.28),
                SynthNote(160, 200, 659.25, volume = 0.25, harmonicMix = 0.38, shimmerMix = 0.30),
                SynthNote(240, 220, 880.00, volume = 0.27, harmonicMix = 0.35, shimmerMix = 0.35),
                SynthNote(320, 290, 1108.73, volume = 0.24, harmonicMix = 0.28, shimmerMix = 0.40)
            ),
            echoFeedback = 0.32
        )
    }

    fun playReward() {
        playPolySynth(
            totalMs = 420,
            notes = listOf(
                SynthNote(0, 160, 587.33, volume = 0.24, harmonicMix = 0.30, shimmerMix = 0.32),
                SynthNote(70, 180, 739.99, volume = 0.24, harmonicMix = 0.28, shimmerMix = 0.36),
                SynthNote(140, 260, 880.00, volume = 0.26, harmonicMix = 0.25, shimmerMix = 0.42),
                SynthNote(200, 210, 1174.66, volume = 0.22, harmonicMix = 0.20, shimmerMix = 0.45)
            ),
            echoFeedback = 0.30
        )
    }

    fun playVictory() {
        playPolySynth(
            totalMs = 760,
            notes = listOf(
                SynthNote(0, 220, 523.25, volume = 0.24, harmonicMix = 0.42, shimmerMix = 0.24),
                SynthNote(95, 220, 659.25, volume = 0.25, harmonicMix = 0.40, shimmerMix = 0.26),
                SynthNote(190, 240, 783.99, volume = 0.26, harmonicMix = 0.40, shimmerMix = 0.28),
                SynthNote(290, 420, 1046.50, volume = 0.28, harmonicMix = 0.35, shimmerMix = 0.36),
                SynthNote(290, 420, 523.25, volume = 0.18, harmonicMix = 0.45, shimmerMix = 0.15)
            ),
            echoFeedback = 0.34
        )
    }

    fun playDefeat() {
        playPolySynth(
            totalMs = 640,
            notes = listOf(
                SynthNote(0, 240, 392.00, volume = 0.24, harmonicMix = 0.48, shimmerMix = 0.12),
                SynthNote(140, 250, 349.23, volume = 0.24, harmonicMix = 0.48, shimmerMix = 0.10),
                SynthNote(290, 340, 261.63, volume = 0.26, harmonicMix = 0.52, shimmerMix = 0.08)
            ),
            echoFeedback = 0.28
        )
    }

    private fun playPolySynth(
        totalMs: Int,
        notes: List<SynthNote>,
        echoFeedback: Double
    ) {
        if (!enabled) return
        scope.launch {
            runCatching {
                val totalSamples = (SAMPLE_RATE * totalMs) / 1000
                if (totalSamples <= 0) return@runCatching
                val mix = DoubleArray(totalSamples)

                for (note in notes) {
                    val startSample = (SAMPLE_RATE * note.startMs) / 1000
                    val noteSamples = (SAMPLE_RATE * note.durationMs) / 1000
                    val attackSamples = (SAMPLE_RATE * 6) / 1000 // 6ms smooth attack
                    for (i in 0 until noteSamples) {
                        val idx = startSample + i
                        if (idx >= totalSamples) break
                        val t = i.toDouble() / SAMPLE_RATE
                        val frac = i.toDouble() / noteSamples.coerceAtLeast(1)
                        val attackEnv = if (i < attackSamples) i.toDouble() / attackSamples.coerceAtLeast(1) else 1.0
                        val decayEnv = exp(-4.2 * frac)
                        val env = attackEnv * decayEnv

                        // Rich multi-harmonic voice (Fundamental + Warm 2nd + Crystal 3rd/Octave)
                        val fund = sin(2.0 * PI * note.freqHz * t)
                        val warm2 = sin(2.0 * PI * (note.freqHz * 2.0) * t) * note.harmonicMix
                        val fifth = sin(2.0 * PI * (note.freqHz * 1.5) * t) * (note.harmonicMix * 0.42)
                        val shimmer = sin(2.0 * PI * (note.freqHz * 3.0) * t) * note.shimmerMix

                        mix[idx] += (fund + warm2 + fifth + shimmer) * env * note.volume
                    }
                }

                // Subtle single-tap synth echo (~75ms) for spacious arena feel
                val echoDelay = (SAMPLE_RATE * 75) / 1000
                if (echoFeedback > 0.0 && echoDelay < totalSamples) {
                    for (i in echoDelay until totalSamples) {
                        mix[i] += mix[i - echoDelay] * echoFeedback
                    }
                }

                val pcm = ShortArray(totalSamples)
                for (i in 0 until totalSamples) {
                    val softClipped = tanh(mix[i] * 1.15)
                    pcm[i] = (softClipped * Short.MAX_VALUE * 0.88)
                        .toInt()
                        .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                        .toShort()
                }
                writeAudio(pcm)
            }
        }
    }

    private fun playImpactAndSweep(
        durationMs: Int,
        startFreq: Double,
        endFreq: Double,
        noiseAmount: Double,
        gain: Double
    ) {
        if (!enabled) return
        scope.launch {
            runCatching {
                val count = (SAMPLE_RATE * durationMs) / 1000
                if (count <= 0) return@runCatching
                val pcm = ShortArray(count)
                val rng = Random(System.nanoTime())
                var phase = 0.0
                var subPhase = 0.0
                var lowPassNoise = 0.0
                for (i in 0 until count) {
                    val frac = i.toDouble() / count
                    val freq = startFreq * (endFreq / startFreq).pow(frac)
                    phase += 2.0 * PI * freq / SAMPLE_RATE
                    subPhase += 2.0 * PI * (freq * 0.5) / SAMPLE_RATE

                    val white = rng.nextDouble(-1.0, 1.0)
                    lowPassNoise = lowPassNoise * 0.72 + white * 0.28

                    val env = exp(-4.8 * frac) * (1.0 - frac * 0.3)
                    val tone = sin(phase) * 0.65 + sin(subPhase) * 0.45
                    val mixed = (tone + lowPassNoise * noiseAmount) * env * gain
                    val saturated = tanh(mixed * 1.3)
                    pcm[i] = (saturated * Short.MAX_VALUE * 0.90)
                        .toInt()
                        .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                        .toShort()
                }
                writeAudio(pcm)
            }
        }
    }

    private fun writeAudio(pcm: ShortArray) {
        val byteLen = pcm.size * 2
        val minBuf = AudioTrack.getMinBufferSize(
            SAMPLE_RATE,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        ).coerceAtLeast(byteLen)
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
                    .setSampleRate(SAMPLE_RATE)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build()
            )
            .setBufferSizeInBytes(minBuf)
            .setTransferMode(AudioTrack.MODE_STATIC)
            .build()
        track.write(pcm, 0, pcm.size)
        track.play()
        val durationMs = (pcm.size * 1000L) / SAMPLE_RATE + 45L
        Thread.sleep(durationMs)
        track.stop()
        track.release()
    }
}
