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
    BASS_BOOST("Бас-буст", listOf(550, 360, 40, 0, 120), 680),
    DEEP_SUB("Глубокий бас", listOf(700, 420, 0, -50, 160), 860),
    SPATIAL_3D("3D Сцена", listOf(300, 140, 60, 320, 520), 420),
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
    val bassBoostEnabled: Boolean = false,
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
        audioPitch: Float = 1.0f,
        bassBoostEnabled: Boolean = bassStrength > 0,
        bandLevelsMillibels: List<Int>? = null
    ) {
        val safeBalance = stereoBalance.coerceIn(-1f, 1f)
        val safePitch = audioPitch.coerceIn(0.75f, 1.25f)
        val safeBass = bassStrength.coerceIn(0, 1000)
        val safeVirt = virtualizerStrength.coerceIn(0, 1000)
        VolnaStereoDspProcessor.updateSettings(
            balance = safeBalance,
            mono = monoAudioEnabled,
            normalize = normalizeVolumeEnabled,
            bassStrength = if (eqEnabled && bassBoostEnabled) safeBass else 0,
            spatial3dEnabled = virtualizerEnabled,
            spatial3dStrength = safeVirt
        )
        _state.update { s ->
            val fallbackLevels = List(s.bandLevelsMillibels.size) { idx ->
                preset.bandOffsetsDb.getOrElse(idx) { 0 }.coerceIn(s.minMillibels, s.maxMillibels)
            }
            val levels = if (bandLevelsMillibels != null && bandLevelsMillibels.size == s.bandLevelsMillibels.size) {
                bandLevelsMillibels.map { it.coerceIn(s.minMillibels, s.maxMillibels) }
            } else {
                fallbackLevels
            }
            s.copy(
                isEnabled = eqEnabled,
                selectedPreset = preset,
                bandLevelsMillibels = levels,
                bassBoostEnabled = bassBoostEnabled,
                bassBoostStrength = safeBass,
                loudnessEnabled = loudnessEnabled,
                loudnessGainMb = loudnessGainMb.coerceIn(0, 1500),
                virtualizerEnabled = virtualizerEnabled,
                virtualizerStrength = safeVirt,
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
            bassBoostEnabled = s.bassBoostEnabled,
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
        val safeBass = profile.bassBoostStrength.coerceIn(0, 1000)
        val safeVirt = profile.virtualizerStrength.coerceIn(0, 1000)
        val bassOn = profile.bassBoostEnabled
        VolnaStereoDspProcessor.updateSettings(
            balance = safeBalance,
            mono = profile.monoAudioEnabled,
            normalize = profile.normalizeVolumeEnabled,
            bassStrength = if (profile.eqEnabled && bassOn) safeBass else 0,
            spatial3dEnabled = profile.virtualizerEnabled,
            spatial3dStrength = safeVirt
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
                bassBoostEnabled = bassOn,
                bassBoostStrength = safeBass,
                loudnessEnabled = profile.loudnessEnabled,
                loudnessGainMb = profile.loudnessGainMb.coerceIn(0, 1500),
                virtualizerEnabled = profile.virtualizerEnabled,
                virtualizerStrength = safeVirt,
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
        _state.update { s ->
            VolnaStereoDspProcessor.updateSettings(
                bassStrength = if (enabled && s.bassBoostEnabled) s.bassBoostStrength else 0
            )
            s.copy(isEnabled = enabled)
        }
        scope.launch {
            runCatching {
                val s = _state.value
                equalizer?.enabled = enabled
                bassBoost?.enabled = enabled && s.bassBoostEnabled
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
            val spatialOn = if (preset == EqPreset.SPATIAL_3D) true else s.virtualizerEnabled
            val spatialStr = if (preset == EqPreset.SPATIAL_3D) s.virtualizerStrength.coerceAtLeast(650) else s.virtualizerStrength
            val bassOn = preset.bassStrength > 0
            val bassStr = if (bassOn) preset.bassStrength else s.bassBoostStrength
            VolnaStereoDspProcessor.updateSettings(
                bassStrength = if (bassOn) bassStr else 0,
                spatial3dEnabled = spatialOn,
                spatial3dStrength = spatialStr
            )
            s.copy(
                isEnabled = true,
                selectedPreset = preset,
                bandLevelsMillibels = levels,
                bassBoostEnabled = bassOn,
                bassBoostStrength = bassStr,
                virtualizerEnabled = spatialOn,
                virtualizerStrength = spatialStr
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

    fun setBassBoostEnabled(enabled: Boolean) {
        _state.update { s ->
            val effectiveStrength = if (enabled && s.bassBoostStrength <= 0) 520 else s.bassBoostStrength
            val effectiveEqEnabled = if (enabled) true else s.isEnabled
            VolnaStereoDspProcessor.updateSettings(
                bassStrength = if (effectiveEqEnabled && enabled) effectiveStrength else 0
            )
            s.copy(
                isEnabled = effectiveEqEnabled,
                bassBoostEnabled = enabled,
                bassBoostStrength = effectiveStrength
            )
        }
        scope.launch { applyCurrentSettingsInternal() }
    }

    fun setBassBoost(strength: Int) {
        val clamped = strength.coerceIn(0, 1000)
        val bassOn = clamped > 0
        VolnaStereoDspProcessor.updateSettings(bassStrength = clamped)
        _state.update { it.copy(isEnabled = true, bassBoostEnabled = bassOn, bassBoostStrength = clamped) }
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
        _state.update { s ->
            val effectiveStrength = if (enabled && s.virtualizerStrength <= 0) 450 else s.virtualizerStrength
            VolnaStereoDspProcessor.updateSettings(
                spatial3dEnabled = enabled,
                spatial3dStrength = effectiveStrength
            )
            s.copy(virtualizerEnabled = enabled, virtualizerStrength = effectiveStrength)
        }
        scope.launch { applyCurrentSettingsInternal() }
    }

    fun setVirtualizerStrength(strength: Int) {
        val clamped = strength.coerceIn(0, 1000)
        val virtOn = clamped > 0
        VolnaStereoDspProcessor.updateSettings(
            spatial3dEnabled = virtOn,
            spatial3dStrength = clamped
        )
        _state.update { it.copy(virtualizerEnabled = virtOn, virtualizerStrength = clamped) }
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
                val activeBass = s.isEnabled && s.bassBoostEnabled
                bass.enabled = activeBass
                if (bass.strengthSupported) {
                    bass.setStrength((if (activeBass) s.bassBoostStrength else 0).toShort())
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
                    virt.setStrength((if (s.virtualizerEnabled) s.virtualizerStrength else 0).toShort())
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
