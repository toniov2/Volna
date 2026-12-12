package com.example.player

import android.Manifest
import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothA2dp
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothHeadset
import android.bluetooth.BluetoothManager
import android.bluetooth.BluetoothProfile
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.media.AudioDeviceCallback
import android.media.AudioDeviceInfo
import android.media.AudioManager
import android.os.Build
import androidx.compose.runtime.Immutable
import androidx.core.content.ContextCompat
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

@Immutable
data class BluetoothAudioDeviceInfo(
    val isConnected: Boolean = false,
    val deviceName: String = "",
    val batteryPercent: Int? = null,
    val leftBattery: Int? = null,
    val rightBattery: Int? = null,
    val caseBattery: Int? = null,
    val isWired: Boolean = false,
    val needsPermissionForBattery: Boolean = false
)

/**
 * Real-time Bluetooth & wired audio output monitor with headphone battery reporting
 * (supports HFP/A2DP getBatteryLevel + Android 10+ Fast Pair metadata for Redmi Buds / TWS).
 */
class BluetoothAudioMonitor(
    private val context: Context,
    private val onAudioHeadphonesConnected: () -> Unit = {}
) {
    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
    private val bluetoothManager = context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
    private val bluetoothAdapter: BluetoothAdapter? = bluetoothManager?.adapter

    private val _state = MutableStateFlow(BluetoothAudioDeviceInfo())
    val state: StateFlow<BluetoothAudioDeviceInfo> = _state.asStateFlow()

    private var wasBluetoothConnected = false
    private var a2dpProxy: BluetoothProfile? = null
    private var headsetProxy: BluetoothProfile? = null
    private var lastExtraBattery: Pair<String?, Int>? = null
    private var started = false

    private val profileListener = object : BluetoothProfile.ServiceListener {
        override fun onServiceConnected(profile: Int, proxy: BluetoothProfile) {
            if (profile == BluetoothProfile.A2DP) a2dpProxy = proxy
            if (profile == BluetoothProfile.HEADSET) headsetProxy = proxy
            refreshDeviceState(triggerAutoPlay = false)
        }

        override fun onServiceDisconnected(profile: Int) {
            if (profile == BluetoothProfile.A2DP) a2dpProxy = null
            if (profile == BluetoothProfile.HEADSET) headsetProxy = null
        }
    }

    private val audioDeviceCallback = object : AudioDeviceCallback() {
        override fun onAudioDevicesAdded(addedDevices: Array<out AudioDeviceInfo>) {
            val hasNewBt = addedDevices.any { isBluetoothAudioType(it.type) }
            refreshDeviceState(triggerAutoPlay = hasNewBt)
        }

        override fun onAudioDevicesRemoved(removedDevices: Array<out AudioDeviceInfo>) {
            refreshDeviceState(triggerAutoPlay = false)
        }
    }

    private val receiver = object : BroadcastReceiver() {
        override fun onReceive(ctx: Context?, intent: Intent?) {
            val action = intent?.action ?: return
            if (action == "android.bluetooth.device.action.BATTERY_LEVEL_CHANGED") {
                val device = extractBluetoothDevice(intent)
                val level = intent.getIntExtra("android.bluetooth.device.extra.BATTERY_LEVEL", -1)
                if (level in 0..100) {
                    lastExtraBattery = device?.address to level
                }
            }
            val connectedEvent = action == BluetoothDevice.ACTION_ACL_CONNECTED ||
                (action == BluetoothA2dp.ACTION_CONNECTION_STATE_CHANGED &&
                    intent.getIntExtra(BluetoothProfile.EXTRA_STATE, -1) == BluetoothProfile.STATE_CONNECTED) ||
                (action == BluetoothHeadset.ACTION_CONNECTION_STATE_CHANGED &&
                    intent.getIntExtra(BluetoothProfile.EXTRA_STATE, -1) == BluetoothProfile.STATE_CONNECTED)

            refreshDeviceState(triggerAutoPlay = connectedEvent)
        }
    }

    fun start() {
        if (started) {
            refreshDeviceState(triggerAutoPlay = false)
            return
        }
        started = true
        runCatching {
            audioManager?.registerAudioDeviceCallback(audioDeviceCallback, null)
        }
        runCatching {
            val filter = IntentFilter().apply {
                addAction(BluetoothDevice.ACTION_ACL_CONNECTED)
                addAction(BluetoothDevice.ACTION_ACL_DISCONNECTED)
                addAction(BluetoothA2dp.ACTION_CONNECTION_STATE_CHANGED)
                addAction(BluetoothHeadset.ACTION_CONNECTION_STATE_CHANGED)
                addAction("android.bluetooth.device.action.BATTERY_LEVEL_CHANGED")
                addAction(AudioManager.ACTION_HEADSET_PLUG)
            }
            ContextCompat.registerReceiver(
                context,
                receiver,
                filter,
                ContextCompat.RECEIVER_EXPORTED
            )
        }
        bindBluetoothProfilesIfPermitted()
        refreshDeviceState(triggerAutoPlay = false)
    }

    fun stop() {
        if (!started) return
        started = false
        runCatching { audioManager?.unregisterAudioDeviceCallback(audioDeviceCallback) }
        runCatching { context.unregisterReceiver(receiver) }
        runCatching {
            a2dpProxy?.let { bluetoothAdapter?.closeProfileProxy(BluetoothProfile.A2DP, it) }
            headsetProxy?.let { bluetoothAdapter?.closeProfileProxy(BluetoothProfile.HEADSET, it) }
        }
        a2dpProxy = null
        headsetProxy = null
    }

    fun hasBluetoothPermission(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.BLUETOOTH_CONNECT
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    @SuppressLint("MissingPermission")
    fun bindBluetoothProfilesIfPermitted() {
        if (!hasBluetoothPermission()) return
        val adapter = bluetoothAdapter ?: return
        runCatching {
            if (a2dpProxy == null) {
                adapter.getProfileProxy(context, profileListener, BluetoothProfile.A2DP)
            }
            if (headsetProxy == null) {
                adapter.getProfileProxy(context, profileListener, BluetoothProfile.HEADSET)
            }
        }
    }

    @SuppressLint("MissingPermission")
    fun refreshDeviceState(triggerAutoPlay: Boolean = false) {
        val permGranted = hasBluetoothPermission()
        if (permGranted && (a2dpProxy == null || headsetProxy == null)) {
            bindBluetoothProfilesIfPermitted()
        }

        val audioDevices = runCatching {
            audioManager?.getDevices(AudioManager.GET_DEVICES_OUTPUTS)?.toList().orEmpty()
        }.getOrDefault(emptyList())

        val activeBtOutput = audioDevices.firstOrNull { isBluetoothAudioType(it.type) }
        val activeWired = audioDevices.firstOrNull {
            it.type == AudioDeviceInfo.TYPE_WIRED_HEADSET ||
                it.type == AudioDeviceInfo.TYPE_WIRED_HEADPHONES ||
                (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && it.type == AudioDeviceInfo.TYPE_USB_HEADSET)
        }

        var btDevice: BluetoothDevice? = null
        if (permGranted) {
            btDevice = runCatching {
                val connected = mutableListOf<BluetoothDevice>()
                a2dpProxy?.connectedDevices?.let { connected.addAll(it) }
                headsetProxy?.connectedDevices?.let { connected.addAll(it) }
                val activeName = activeBtOutput?.productName?.toString()
                connected.firstOrNull { d ->
                    !activeName.isNullOrBlank() && d.name.equals(activeName, ignoreCase = true)
                } ?: connected.firstOrNull()
            }.getOrNull()
        }

        val isBtConnected = activeBtOutput != null || btDevice != null
        if (isBtConnected) {
            val deviceName = runCatching {
                btDevice?.name?.takeIf { it.isNotBlank() }
                    ?: activeBtOutput?.productName?.toString()?.takeIf { it.isNotBlank() }
                    ?: "Bluetooth"
            }.getOrDefault("Bluetooth")

            val batteryInfo = if (permGranted && btDevice != null) {
                readBatteryMetadata(btDevice)
            } else {
                BatteryReadout(main = lastExtraBattery?.second)
            }

            _state.value = BluetoothAudioDeviceInfo(
                isConnected = true,
                deviceName = deviceName,
                batteryPercent = batteryInfo.main,
                leftBattery = batteryInfo.left,
                rightBattery = batteryInfo.right,
                caseBattery = batteryInfo.caseLevel,
                isWired = false,
                needsPermissionForBattery = !permGranted && batteryInfo.main == null
            )

            if (triggerAutoPlay && !wasBluetoothConnected) {
                onAudioHeadphonesConnected()
            }
            wasBluetoothConnected = true
        } else if (activeWired != null) {
            wasBluetoothConnected = false
            _state.value = BluetoothAudioDeviceInfo(
                isConnected = true,
                deviceName = activeWired.productName?.toString()?.takeIf { it.isNotBlank() } ?: "Headphones",
                isWired = true
            )
        } else {
            wasBluetoothConnected = false
            _state.value = BluetoothAudioDeviceInfo()
        }
    }

    private data class BatteryReadout(
        val main: Int? = null,
        val left: Int? = null,
        val right: Int? = null,
        val caseLevel: Int? = null
    )

    @SuppressLint("MissingPermission")
    private fun readBatteryMetadata(device: BluetoothDevice): BatteryReadout {
        val left = readIntMetadata(device, 10)   // METADATA_UNTETHERED_LEFT_BATTERY
        val right = readIntMetadata(device, 11)  // METADATA_UNTETHERED_RIGHT_BATTERY
        val caseLvl = readIntMetadata(device, 12) // METADATA_UNTETHERED_CASE_BATTERY
        var main = readIntMetadata(device, 18)   // METADATA_MAIN_BATTERY

        if (main == null) {
            val legacyLevel = runCatching {
                val method = BluetoothDevice::class.java.getMethod("getBatteryLevel")
                (method.invoke(device) as? Int)?.takeIf { it in 0..100 }
            }.getOrNull()
            main = legacyLevel
        }
        if (main == null && lastExtraBattery?.first == device.address) {
            main = lastExtraBattery?.second
        }
        if (main == null) {
            val buds = listOfNotNull(left, right)
            if (buds.isNotEmpty()) main = buds.minOrNull()
        }
        return BatteryReadout(main = main, left = left, right = right, caseLevel = caseLvl)
    }

    private fun readIntMetadata(device: BluetoothDevice, key: Int): Int? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return null
        return runCatching {
            val method = BluetoothDevice::class.java.getMethod("getMetadata", Int::class.javaPrimitiveType)
            val bytes = method.invoke(device, key) as? ByteArray ?: return null
            val parsed = bytes.toString(Charsets.UTF_8).trim().toIntOrNull()
            parsed?.takeIf { it in 0..100 }
        }.getOrNull()
    }

    private fun isBluetoothAudioType(type: Int): Boolean {
        return type == AudioDeviceInfo.TYPE_BLUETOOTH_A2DP ||
            type == AudioDeviceInfo.TYPE_BLUETOOTH_SCO ||
            (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
                (type == AudioDeviceInfo.TYPE_BLE_HEADSET || type == AudioDeviceInfo.TYPE_BLE_SPEAKER)) ||
            type == AudioDeviceInfo.TYPE_HEARING_AID
    }

    @Suppress("DEPRECATION")
    private fun extractBluetoothDevice(intent: Intent): BluetoothDevice? {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE, BluetoothDevice::class.java)
        } else {
            intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE)
        }
    }
}
