package com.example.player

import android.content.Context
import android.media.AudioDeviceInfo
import android.media.AudioManager
import android.media.MediaCodecInfo
import android.media.MediaCodecList
import android.media.Spatializer
import android.os.Build
import androidx.compose.runtime.Immutable

@Immutable
data class AudioOutputDeviceCapability(
    val name: String,
    val typeLabel: String,
    val sampleRatesHz: List<Int>,
    val isWireless: Boolean,
    val isHighResCapable: Boolean
)

@Immutable
data class AudioDecoderCapability(
    val formatLabel: String,
    val mimeType: String,
    val codecName: String,
    val isHardwareAccelerated: Boolean
)

@Immutable
data class AudioCapabilitiesReport(
    val outputDevices: List<AudioOutputDeviceCapability> = emptyList(),
    val decoders: List<AudioDecoderCapability> = emptyList(),
    val spatializerSupported: Boolean = false,
    val spatializerEnabled: Boolean = false,
    val androidVersionLabel: String = "",
    val maxReportedSampleRateHz: Int = 48000,
    val lowLatencySupported: Boolean = false
)

object AudioCapabilitiesInspector {

    private val trackedMimeFormats = listOf(
        "FLAC" to "audio/flac",
        "OPUS" to "audio/opus",
        "Vorbis (OGG)" to "audio/vorbis",
        "ALAC" to "audio/alac",
        "AAC" to "audio/mp4a-latm",
        "MP3" to "audio/mpeg",
        "WAV / PCM" to "audio/raw"
    )

    fun inspect(context: Context): AudioCapabilitiesReport {
        val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
        val devices = inspectOutputDevices(audioManager)
        val decoders = inspectAudioDecoders()

        var spatialSupported = false
        var spatialEnabled = false
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && audioManager != null) {
            runCatching {
                val spatializer = audioManager.spatializer
                spatialSupported = spatializer.immersiveAudioLevel != Spatializer.SPATIALIZER_IMMERSIVE_LEVEL_NONE
                spatialEnabled = spatializer.isAvailable && spatializer.isEnabled
            }
        }

        val lowLatency = runCatching {
            context.packageManager.hasSystemFeature("android.hardware.audio.low_latency")
        }.getOrDefault(false)

        val maxSampleRate = devices.flatMap { it.sampleRatesHz }.maxOrNull() ?: 48000

        return AudioCapabilitiesReport(
            outputDevices = devices,
            decoders = decoders,
            spatializerSupported = spatialSupported,
            spatializerEnabled = spatialEnabled,
            androidVersionLabel = "Android ${Build.VERSION.RELEASE ?: Build.VERSION.SDK_INT} (API ${Build.VERSION.SDK_INT})",
            maxReportedSampleRateHz = maxSampleRate,
            lowLatencySupported = lowLatency
        )
    }

    private fun inspectOutputDevices(audioManager: AudioManager?): List<AudioOutputDeviceCapability> {
        if (audioManager == null) return emptyList()
        return runCatching {
            audioManager.getDevices(AudioManager.GET_DEVICES_OUTPUTS)
                .map { device ->
                    val rates = device.sampleRates.toList().sorted()
                    val isWireless = device.type == AudioDeviceInfo.TYPE_BLUETOOTH_A2DP ||
                        device.type == AudioDeviceInfo.TYPE_BLUETOOTH_SCO ||
                        (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
                            (device.type == AudioDeviceInfo.TYPE_BLE_HEADSET ||
                                device.type == AudioDeviceInfo.TYPE_BLE_SPEAKER))
                    val isUsbHeadset = Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
                        device.type == AudioDeviceInfo.TYPE_USB_HEADSET
                    val highRes = rates.any { it >= 96000 } || isUsbHeadset ||
                        device.type == AudioDeviceInfo.TYPE_USB_DEVICE ||
                        device.type == AudioDeviceInfo.TYPE_WIRED_HEADPHONES ||
                        device.type == AudioDeviceInfo.TYPE_WIRED_HEADSET
                    AudioOutputDeviceCapability(
                        name = device.productName?.toString()?.takeIf { it.isNotBlank() } ?: mapDeviceTypeLabel(device.type),
                        typeLabel = mapDeviceTypeLabel(device.type),
                        sampleRatesHz = rates,
                        isWireless = isWireless,
                        isHighResCapable = highRes
                    )
                }
        }.getOrDefault(emptyList())
    }

    private fun inspectAudioDecoders(): List<AudioDecoderCapability> {
        val codecInfos = runCatching {
            MediaCodecList(MediaCodecList.REGULAR_CODECS).codecInfos.toList()
        }.getOrDefault(emptyList())

        val results = mutableListOf<AudioDecoderCapability>()
        for ((label, mime) in trackedMimeFormats) {
            val matching = codecInfos.filter { info ->
                !info.isEncoder && info.supportedTypes.any { it.equals(mime, ignoreCase = true) }
            }
            val preferred = matching.firstOrNull { isHardwareCodec(it) } ?: matching.firstOrNull()
            if (preferred != null) {
                results.add(
                    AudioDecoderCapability(
                        formatLabel = label,
                        mimeType = mime,
                        codecName = preferred.name,
                        isHardwareAccelerated = isHardwareCodec(preferred)
                    )
                )
            }
        }
        return results
    }

    private fun isHardwareCodec(info: MediaCodecInfo): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            info.isHardwareAccelerated
        } else {
            val lower = info.name.lowercase()
            !lower.startsWith("omx.google.") && !lower.startsWith("c2.android.")
        }
    }

    private fun mapDeviceTypeLabel(type: Int): String = when (type) {
        AudioDeviceInfo.TYPE_BUILTIN_SPEAKER -> "Speaker"
        AudioDeviceInfo.TYPE_BUILTIN_EARPIECE -> "Earpiece"
        AudioDeviceInfo.TYPE_WIRED_HEADSET -> "Wired Headset"
        AudioDeviceInfo.TYPE_WIRED_HEADPHONES -> "Wired Headphones"
        AudioDeviceInfo.TYPE_BLUETOOTH_A2DP -> "Bluetooth A2DP"
        AudioDeviceInfo.TYPE_BLUETOOTH_SCO -> "Bluetooth SCO"
        AudioDeviceInfo.TYPE_USB_DEVICE -> "USB Audio"
        AudioDeviceInfo.TYPE_HDMI -> "HDMI"
        else -> {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && type == AudioDeviceInfo.TYPE_USB_HEADSET) {
                "USB Headset"
            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
                (type == AudioDeviceInfo.TYPE_BLE_HEADSET || type == AudioDeviceInfo.TYPE_BLE_SPEAKER)
            ) {
                "LE Audio"
            } else {
                "Audio Output"
            }
        }
    }
}
