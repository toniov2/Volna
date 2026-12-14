package com.example.player

import android.media.audiofx.BassBoost
import android.media.audiofx.Equalizer
import android.media.audiofx.LoudnessEnhancer
import androidx.annotation.OptIn
import androidx.media3.common.util.UnstableApi
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class EqPreset(val title: String, val bandOffsetsDb: List<Int>, val bassStrength: Int) {
    NORMAL("Обычный", listOf(0, 0, 0, 0, 0), 0),
    BASS_BOOST("Бас-буст", listOf(500, 350, 50, 0, 100), 650),
    ELECTRONIC("Электроника", listOf(450, 200, -100, 250, 450), 450),
    VOCAL("Вокал", listOf(-150, 100, 450, 350, 100), 100),
    ROCK("Рок", listOf(400, 200, -100, 250, 400), 350),
    NIGHT("Ночной", listOf(200, 100, 0, -150, -250), 250)
}

data class AudioEffectsState(
    val isSupported: Boolean = true,
    val isLoudnessSupported: Boolean = true,
    val isVirtualizerSupported: Boolean = true,
    val isEnabled: Boolean = false,
    val selectedPreset: EqPreset = EqPreset.NORMAL,
    val bandLevelsMillibels: List<Int> = listOf(0, 0, 0, 0, 0),
    val bandFreqLabels: List<String> = listOf("60 Гц", "230 Гц", "910 Гц", "3.6 кГц", "14 кГц"),
    val minMillibels: Int = -1500,
    val maxMillibels: Int = 1500,
    val bassBoostStrength: Int = 0,
    val loudnessEnabled: Boolean = false,
    val loudnessGainMb: Int = 400,
    val virtualizerEnabled: Boolean = false,
    val virtualizerStrength: Int = 450,
    val stereoBalance: Float = 0f,
    val monoAudioEnabled: Boolean = false,
    val normalizeVolumeEnabled: Boolean = false,
    val skipSilenceEnabled: Boolean = false,
    val audioPitch: Float = 1.0f
)

@OptIn(UnstableApi::class)
@kotlin.OptIn(ExperimentalCoroutinesApi::class)
object AudioEffectsManager {
    private val effectDispatcher = Dispatchers.IO.limitedParallelism(1)
    private val scope = CoroutineScope(SupervisorJob() + effectDispatcher)

    private var equalizer: Equalizer? = null
    private var bassBoost: BassBoost? = null
    private var loudnessEnhancer: LoudnessEnhancer? = null
    @Suppress("DEPRECATION")
    private var virtualizer: android.media.audiofx.Virtualizer? = null
    private var currentSessionId: Int = 0

    private val _state = MutableStateFlow(AudioEffectsState())
    val state: StateFlow<AudioEffectsState> = _state.asStateFlow()

    fun restorePersistedSettings(
        eqEnabled: Boolean,
        preset: EqPreset,
        bassStrength: Int,
        loudnessEnabled: Boolean,
        loudnessGainMb: Int,
        virtualizerEnabled: Boolean,
        virtualizerStrength: Int,
        stereoBalance: Float = 0f,
        monoAudioEnabled: Boolean = false,
        normalizeVolumeEnabled: Boolean = false,
        skipSilenceEnabled: Boolean = false,
        audioPitch: Float = 1.0f
    ) {
        val safeBalance = stereoBalance.coerceIn(-1f, 1f)
        val safePitch = audioPitch.coerceIn(0.75f, 1.25f)
        VolnaStereoDspProcessor.updateSettings(
            balance = safeBalance,
            mono = monoAudioEnabled,
            normalize = normalizeVolumeEnabled
        )
        _state.update { s ->
            val levels = List(s.bandLevelsMillibels.size) { idx ->
                preset.bandOffsetsDb.getOrElse(idx) { 0 }.coerceIn(s.minMillibels, s.maxMillibels)
            }
            s.copy(
                isEnabled = eqEnabled,
                selectedPreset = preset,
                bandLevelsMillibels = levels,
                bassBoostStrength = bassStrength.coerceIn(0, 1000),
                loudnessEnabled = loudnessEnabled,
                loudnessGainMb = loudnessGainMb.coerceIn(0, 1500),
                virtualizerEnabled = virtualizerEnabled,
                virtualizerStrength = virtualizerStrength.coerceIn(0, 1000),
                stereoBalance = safeBalance,
                monoAudioEnabled = monoAudioEnabled,
                normalizeVolumeEnabled = normalizeVolumeEnabled,
                skipSilenceEnabled = skipSilenceEnabled,
                audioPitch = safePitch
            )
        }
        scope.launch { applyCurrentSettingsInternal() }
    }

    fun toDeviceProfile(deviceName: String): com.example.data.local.DeviceEqProfile {
        val s = _state.value
        return com.example.data.local.DeviceEqProfile(
            deviceName = deviceName.trim(),
            eqEnabled = s.isEnabled,
            presetName = s.selectedPreset.name,
            bandLevelsMillibels = s.bandLevelsMillibels,
            bassBoostStrength = s.bassBoostStrength,
            loudnessEnabled = s.loudnessEnabled,
            loudnessGainMb = s.loudnessGainMb,
            virtualizerEnabled = s.virtualizerEnabled,
            virtualizerStrength = s.virtualizerStrength,
            stereoBalance = s.stereoBalance,
            monoAudioEnabled = s.monoAudioEnabled,
            normalizeVolumeEnabled = s.normalizeVolumeEnabled
        )
    }

    fun applyDeviceProfile(profile: com.example.data.local.DeviceEqProfile) {
        val preset = runCatching { EqPreset.valueOf(profile.presetName) }.getOrDefault(EqPreset.NORMAL)
        val safeBalance = profile.stereoBalance.coerceIn(-1f, 1f)
        VolnaStereoDspProcessor.updateSettings(
            balance = safeBalance,
            mono = profile.monoAudioEnabled,
            normalize = profile.normalizeVolumeEnabled
        )
        _state.update { s ->
            val levels = List(s.bandLevelsMillibels.size) { idx ->
                profile.bandLevelsMillibels.getOrElse(idx) {
                    preset.bandOffsetsDb.getOrElse(idx) { 0 }
                }.coerceIn(s.minMillibels, s.maxMillibels)
            }
            s.copy(
                isEnabled = profile.eqEnabled,
                selectedPreset = preset,
                bandLevelsMillibels = levels,
                bassBoostStrength = profile.bassBoostStrength.coerceIn(0, 1000),
                loudnessEnabled = profile.loudnessEnabled,
                loudnessGainMb = profile.loudnessGainMb.coerceIn(0, 1500),
                virtualizerEnabled = profile.virtualizerEnabled,
                virtualizerStrength = profile.virtualizerStrength.coerceIn(0, 1000),
                stereoBalance = safeBalance,
                monoAudioEnabled = profile.monoAudioEnabled,
                normalizeVolumeEnabled = profile.normalizeVolumeEnabled
            )
        }
        scope.launch { applyCurrentSettingsInternal() }
    }

    fun setStereoBalance(balance: Float) {
        val clamped = balance.coerceIn(-1f, 1f)
        VolnaStereoDspProcessor.updateSettings(balance = clamped)
        _state.update { it.copy(stereoBalance = clamped) }
    }

    fun setMonoAudioEnabled(enabled: Boolean) {
        VolnaStereoDspProcessor.updateSettings(mono = enabled)
        _state.update { it.copy(monoAudioEnabled = enabled) }
    }

    fun setNormalizeVolumeEnabled(enabled: Boolean) {
        VolnaStereoDspProcessor.updateSettings(normalize = enabled)
        _state.update { it.copy(normalizeVolumeEnabled = enabled) }
    }

    fun setSkipSilenceEnabled(enabled: Boolean) {
        _state.update { it.copy(skipSilenceEnabled = enabled) }
    }

    fun setAudioPitch(pitch: Float) {
        _state.update { it.copy(audioPitch = pitch.coerceIn(0.75f, 1.25f)) }
    }

    fun attachToSession(audioSessionId: Int) {
        if (audioSessionId <= 0 || audioSessionId == currentSessionId) return
        scope.launch {
            if (audioSessionId <= 0 || audioSessionId == currentSessionId) return@launch
            releaseInternal()
            runCatching {
                val eq = Equalizer(0, audioSessionId)
                val bass = BassBoost(0, audioSessionId)
                equalizer = eq
                bassBoost = bass
                currentSessionId = audioSessionId

                val numBands = eq.numberOfBands.toInt().coerceAtLeast(1)
                val range = eq.bandLevelRange
                val minMb = range[0].toInt()
                val maxMb = range[1].toInt()
                val labels = (0 until numBands).map { idx ->
                    val hz = eq.getCenterFreq(idx.toShort()) / 1000
                    if (hz >= 1000) "${hz / 1000}.${(hz % 1000) / 100} кГц" else "$hz Гц"
                }

                val loudnessOk = runCatching {
                    loudnessEnhancer = LoudnessEnhancer(audioSessionId)
                    true
                }.getOrDefault(false)

                val virtualizerOk = runCatching {
                    @Suppress("DEPRECATION")
                    val v = android.media.audiofx.Virtualizer(0, audioSessionId)
                    virtualizer = v
                    true
                }.getOrDefault(false)

                _state.update {
                    it.copy(
                        isSupported = true,
                        isLoudnessSupported = loudnessOk,
                        isVirtualizerSupported = virtualizerOk,
                        bandFreqLabels = labels,
                        minMillibels = minMb,
                        maxMillibels = maxMb,
                        bandLevelsMillibels = List(numBands) { idx ->
                            it.bandLevelsMillibels.getOrElse(idx) { 0 }.coerceIn(minMb, maxMb)
                        }
                    )
                }
                applyCurrentSettingsInternal()
            }.onFailure {
                releaseInternal()
                _state.update { it.copy(isSupported = false) }
            }
        }
    }

    fun setEnabled(enabled: Boolean) {
        _state.update { it.copy(isEnabled = enabled) }
        scope.launch {
            runCatching {
                equalizer?.enabled = enabled
                bassBoost?.enabled = enabled
                if (enabled) applyCurrentSettingsInternal()
            }
        }
    }

    fun selectPreset(preset: EqPreset) {
        _state.update { s ->
            val count = s.bandLevelsMillibels.size
            val levels = List(count) { idx ->
                preset.bandOffsetsDb.getOrElse(idx) { 0 }.coerceIn(s.minMillibels, s.maxMillibels)
            }
            s.copy(
                isEnabled = true,
                selectedPreset = preset,
                bandLevelsMillibels = levels,
                bassBoostStrength = preset.bassStrength
            )
        }
        scope.launch { applyCurrentSettingsInternal() }
    }

    fun setBandLevel(bandIndex: Int, millibels: Int) {
        _state.update { s ->
            val clamped = millibels.coerceIn(s.minMillibels, s.maxMillibels)
            val updated = s.bandLevelsMillibels.toMutableList()
            if (bandIndex in updated.indices) {
                updated[bandIndex] = clamped
            }
            s.copy(isEnabled = true, bandLevelsMillibels = updated)
        }
        scope.launch { applyCurrentSettingsInternal() }
    }

    fun setBassBoost(strength: Int) {
        val clamped = strength.coerceIn(0, 1000)
        _state.update { it.copy(isEnabled = true, bassBoostStrength = clamped) }
        scope.launch { applyCurrentSettingsInternal() }
    }

    fun setLoudnessEnabled(enabled: Boolean) {
        _state.update { it.copy(loudnessEnabled = enabled) }
        scope.launch { applyCurrentSettingsInternal() }
    }

    fun setLoudnessGain(gainMb: Int) {
        val clamped = gainMb.coerceIn(0, 1500)
        _state.update { it.copy(loudnessEnabled = true, loudnessGainMb = clamped) }
        scope.launch { applyCurrentSettingsInternal() }
    }

    fun setVirtualizerEnabled(enabled: Boolean) {
        _state.update { it.copy(virtualizerEnabled = enabled) }
        scope.launch { applyCurrentSettingsInternal() }
    }

    fun setVirtualizerStrength(strength: Int) {
        val clamped = strength.coerceIn(0, 1000)
        _state.update { it.copy(virtualizerEnabled = true, virtualizerStrength = clamped) }
        scope.launch { applyCurrentSettingsInternal() }
    }

    private fun applyCurrentSettingsInternal() {
        val s = _state.value
        runCatching {
            equalizer?.let { eq ->
                eq.enabled = s.isEnabled
                val bands = eq.numberOfBands.toInt()
                for (i in 0 until bands) {
                    val level = s.bandLevelsMillibels.getOrElse(i) { 0 }
                        .coerceIn(s.minMillibels, s.maxMillibels)
                        .toShort()
                    eq.setBandLevel(i.toShort(), level)
                }
            }
            bassBoost?.let { bass ->
                bass.enabled = s.isEnabled
                if (bass.strengthSupported) {
                    bass.setStrength(s.bassBoostStrength.toShort())
                }
            }
            loudnessEnhancer?.let { le ->
                le.enabled = s.loudnessEnabled
                if (s.loudnessEnabled) {
                    le.setTargetGain(s.loudnessGainMb)
                }
            }
            @Suppress("DEPRECATION")
            virtualizer?.let { virt ->
                virt.enabled = s.virtualizerEnabled
                if (virt.strengthSupported) {
                    virt.setStrength(s.virtualizerStrength.toShort())
                }
            }
        }
    }

    @Suppress("DEPRECATION")
    private fun releaseInternal() {
        runCatching { equalizer?.release() }
        runCatching { bassBoost?.release() }
        runCatching { loudnessEnhancer?.release() }
        runCatching { virtualizer?.release() }
        equalizer = null
        bassBoost = null
        loudnessEnhancer = null
        virtualizer = null
        currentSessionId = 0
    }

    fun release() {
        scope.launch { releaseInternal() }
    }
}
