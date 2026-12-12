package com.example.player

import androidx.annotation.OptIn
import androidx.media3.common.C
import androidx.media3.common.audio.AudioProcessor
import androidx.media3.common.audio.AudioProcessor.AudioFormat
import androidx.media3.common.audio.BaseAudioProcessor
import androidx.media3.common.util.UnstableApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.nio.ByteBuffer
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sqrt

data class AudioMeterSnapshot(
    val bassEnergy: Float = 0f,
    val midEnergy: Float = 0f,
    val peakEnergy: Float = 0f,
    val bars: List<Float> = List(12) { 0f }
)

/**
 * Real-time 16-bit PCM Stereo DSP AudioProcessor for ExoPlayer:
 * - Left / Right channel balance slider (-1f..+1f)
 * - Mono downmix mode (for single-earbud listening)
 * - ReplayGain-style adaptive loudness normalization & soft limiter
 * - Zero-permission real-time beat/waveform energy metering
 */
@OptIn(UnstableApi::class)
object VolnaStereoDspProcessor : BaseAudioProcessor() {

    @Volatile
    var stereoBalance: Float = 0f // -1.0f = full Left, 0f = center, +1.0f = full Right
        private set

    @Volatile
    var monoEnabled: Boolean = false
        private set

    @Volatile
    var normalizeVolumeEnabled: Boolean = false
        private set

    @Volatile
    var preampGainDb: Float = 0f
        private set

    private var smoothedNormGain = 1.0f
    private var smoothedBass = 0f
    private var smoothedMid = 0f
    private var lastMeterUpdateMs = 0L

    private val _meter = MutableStateFlow(AudioMeterSnapshot())
    val meter: StateFlow<AudioMeterSnapshot> = _meter.asStateFlow()

    fun updateSettings(
        balance: Float = stereoBalance,
        mono: Boolean = monoEnabled,
        normalize: Boolean = normalizeVolumeEnabled,
        preampDb: Float = preampGainDb
    ) {
        stereoBalance = balance.coerceIn(-1f, 1f)
        monoEnabled = mono
        normalizeVolumeEnabled = normalize
        preampGainDb = preampDb.coerceIn(-6f, 6f)
    }

    fun resetMeter() {
        smoothedBass = 0f
        smoothedMid = 0f
        _meter.value = AudioMeterSnapshot()
    }

    override fun onConfigure(inputAudioFormat: AudioFormat): AudioFormat {
        if (inputAudioFormat.encoding != C.ENCODING_PCM_16BIT) {
            return AudioFormat.NOT_SET
        }
        if (inputAudioFormat.channelCount !in 1..2) {
            return AudioFormat.NOT_SET
        }
        return inputAudioFormat
    }

    override fun queueInput(inputBuffer: ByteBuffer) {
        val remaining = inputBuffer.remaining()
        if (remaining == 0) return

        val channels = inputAudioFormat.channelCount
        val outputBuffer = replaceOutputBuffer(remaining)

        val bal = stereoBalance.coerceIn(-1f, 1f)
        // Equal-attenuation balance curve: center keeps 1.0/1.0, sliding left attenuates right and vice versa
        val leftGainBase = if (bal > 0f) (1f - bal).coerceIn(0f, 1f) else 1f
        val rightGainBase = if (bal < 0f) (1f + bal).coerceIn(0f, 1f) else 1f
        val mono = monoEnabled
        val norm = normalizeVolumeEnabled
        val baseDbGain = if (preampGainDb != 0f) 10f.pow(preampGainDb / 20f) else 1f

        var sumSq = 0.0
        var lowPassSum = 0.0
        var diffSum = 0.0
        var prevSample = 0f
        var frameCount = 0

        val normGain = if (norm) smoothedNormGain else 1f
        val combinedGainL = leftGainBase * baseDbGain * normGain
        val combinedGainR = rightGainBase * baseDbGain * normGain

        if (channels == 2) {
            while (inputBuffer.remaining() >= 4) {
                val rawL = inputBuffer.short.toFloat() / 32768f
                val rawR = inputBuffer.short.toFloat() / 32768f

                val inL: Float
                val inR: Float
                if (mono) {
                    val m = (rawL + rawR) * 0.5f
                    inL = m
                    inR = m
                } else {
                    inL = rawL
                    inR = rawR
                }

                val outL = softLimit(inL * combinedGainL)
                val outR = softLimit(inR * combinedGainR)

                outputBuffer.putShort((outL * 32767f).toInt().coerceIn(-32768, 32767).toShort())
                outputBuffer.putShort((outR * 32767f).toInt().coerceIn(-32768, 32767).toShort())

                val midMono = (rawL + rawR) * 0.5f
                sumSq += (midMono * midMono).toDouble()
                val delta = midMono - prevSample
                prevSample = midMono
                lowPassSum += abs(midMono).toDouble()
                diffSum += abs(delta).toDouble()
                frameCount++
            }
        } else {
            while (inputBuffer.remaining() >= 2) {
                val raw = inputBuffer.short.toFloat() / 32768f
                val out = softLimit(raw * baseDbGain * normGain)
                outputBuffer.putShort((out * 32767f).toInt().coerceIn(-32768, 32767).toShort())
                sumSq += (raw * raw).toDouble()
                val delta = raw - prevSample
                prevSample = raw
                lowPassSum += abs(raw).toDouble()
                diffSum += abs(delta).toDouble()
                frameCount++
            }
        }

        // Copy any trailing odd bytes safely
        if (inputBuffer.hasRemaining()) {
            outputBuffer.put(inputBuffer)
        }
        outputBuffer.flip()

        if (frameCount > 0) {
            val rms = sqrt(sumSq / frameCount).toFloat().coerceIn(0f, 1f)
            if (norm) {
                val targetGain = if (rms > 0.015f) (0.24f / rms).coerceIn(0.65f, 1.85f) else 1f
                smoothedNormGain = smoothedNormGain * 0.94f + targetGain * 0.06f
            } else {
                smoothedNormGain = 1f
            }

            val now = System.currentTimeMillis()
            if (now - lastMeterUpdateMs >= 42L) {
                lastMeterUpdateMs = now
                val rawEnergy = (lowPassSum / frameCount).toFloat() * 2.4f
                val highDelta = (diffSum / frameCount).toFloat() * 3.2f
                val bassRaw = (rawEnergy - highDelta * 0.35f).coerceIn(0f, 1f)
                val midRaw = (rawEnergy * 0.65f + highDelta * 0.55f).coerceIn(0f, 1f)

                smoothedBass = max(bassRaw, smoothedBass * 0.72f)
                smoothedMid = max(midRaw, smoothedMid * 0.74f)
                val peak = max(smoothedBass, smoothedMid).coerceIn(0f, 1f)

                val bars = List(12) { i ->
                    val phase = i / 11f
                    val shaped = when {
                        i < 4 -> smoothedBass * (0.85f + 0.15f * (1f - phase))
                        i < 8 -> (smoothedBass * 0.45f + smoothedMid * 0.65f)
                        else -> smoothedMid * (0.70f + 0.30f * phase)
                    }
                    shaped.coerceIn(0.06f, 1f)
                }
                _meter.value = AudioMeterSnapshot(
                    bassEnergy = smoothedBass,
                    midEnergy = smoothedMid,
                    peakEnergy = peak,
                    bars = bars
                )
            }
        }
    }

    override fun onFlush(streamMetadata: AudioProcessor.StreamMetadata) {
        smoothedNormGain = 1f
    }

    override fun onReset() {
        smoothedNormGain = 1f
        resetMeter()
    }

    private fun softLimit(x: Float): Float {
        if (x in -0.92f..0.92f) return x
        val sign = if (x >= 0f) 1f else -1f
        val ax = abs(x)
        val excess = ax - 0.92f
        val compressed = 0.92f + (0.08f * (excess / (excess + 0.18f)))
        return sign * min(0.995f, compressed)
    }
}
