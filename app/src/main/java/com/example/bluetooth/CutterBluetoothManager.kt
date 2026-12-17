package com.example.bluetooth

import android.Manifest
import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothGatt
import android.bluetooth.BluetoothGattCallback
import android.bluetooth.BluetoothGattCharacteristic
import android.bluetooth.BluetoothManager
import android.bluetooth.BluetoothProfile
import android.bluetooth.BluetoothSocket
import android.bluetooth.le.ScanCallback
import android.bluetooth.le.ScanResult
import android.bluetooth.le.ScanSettings
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat
import com.example.data.model.BluetoothDeviceKind
import com.example.data.model.ConnectionState
import com.example.data.model.CutJobState
import com.example.data.model.DiscoveredMachine
import com.example.svg.CompiledCutJob
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.io.IOException
import java.util.UUID
import kotlin.math.max

data class BluetoothUiState(
    val isHardwareSupported: Boolean = false,
    val isBluetoothEnabled: Boolean = false,
    val hasPermissions: Boolean = false,
    val isScanning: Boolean = false,
    val bondedDevices: List<DiscoveredMachine> = emptyList(),
    val discoveredDevices: List<DiscoveredMachine> = emptyList(),
    val connectionState: ConnectionState = ConnectionState.Disconnected,
    val cutJobState: CutJobState = CutJobState.Idle,
    val statusBanner: String? = null
)

class CutterBluetoothManager(private val context: Context) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val bluetoothManager = context.getSystemService(BluetoothManager::class.java)
    private val bluetoothAdapter: BluetoothAdapter? = bluetoothManager?.adapter

    private val _uiState = MutableStateFlow(
        BluetoothUiState(
            isHardwareSupported = bluetoothAdapter != null,
            isBluetoothEnabled = bluetoothAdapter?.isEnabled == true,
            hasPermissions = checkPermissions()
        )
    )
    val uiState: StateFlow<BluetoothUiState> = _uiState.asStateFlow()

    private var activeGatt: BluetoothGatt? = null
    private var writableCharacteristic: BluetoothGattCharacteristic? = null
    private var activeSocket: BluetoothSocket? = null
    private var scanTimeoutJob: Job? = null
    private var cutStreamJob: Job? = null
    private var isPaused = false

    private val adapterStateReceiver = object : BroadcastReceiver() {
        override fun onReceive(ctx: Context?, intent: Intent?) {
            if (intent?.action == BluetoothAdapter.ACTION_STATE_CHANGED) {
                val state = intent.getIntExtra(BluetoothAdapter.EXTRA_STATE, BluetoothAdapter.ERROR)
                val enabled = state == BluetoothAdapter.STATE_ON
                _uiState.update {
                    it.copy(
                        isBluetoothEnabled = enabled,
                        connectionState = if (!enabled) ConnectionState.Disconnected else it.connectionState
                    )
                }
                if (enabled && checkPermissions()) {
                    refreshBondedDevices()
                }
            }
        }
    }

    init {
        val filter = IntentFilter(BluetoothAdapter.ACTION_STATE_CHANGED)
        ContextCompat.registerReceiver(
            context,
            adapterStateReceiver,
            filter,
            ContextCompat.RECEIVER_NOT_EXPORTED
        )
        if (checkPermissions() && bluetoothAdapter?.isEnabled == true) {
            refreshBondedDevices()
        }
    }

    fun requiredPermissions(): Array<String> {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            arrayOf(
                Manifest.permission.BLUETOOTH_SCAN,
                Manifest.permission.BLUETOOTH_CONNECT
            )
        } else {
            arrayOf(
                Manifest.permission.BLUETOOTH,
                Manifest.permission.BLUETOOTH_ADMIN,
                Manifest.permission.ACCESS_COARSE_LOCATION
            )
        }
    }

    fun checkPermissions(): Boolean {
        return requiredPermissions().all { perm ->
            ContextCompat.checkSelfPermission(context, perm) == PackageManager.PERMISSION_GRANTED
        }
    }

    fun onPermissionsResult(granted: Boolean) {
        val hasPerm = checkPermissions() || granted
        _uiState.update {
            it.copy(
                hasPermissions = hasPerm,
                isBluetoothEnabled = bluetoothAdapter?.isEnabled == true,
                statusBanner = if (hasPerm) null else "Bluetooth permissions are required to scan and pair cutting machines."
            )
        }
        if (hasPerm && bluetoothAdapter?.isEnabled == true) {
            refreshBondedDevices()
        }
    }

    fun refreshState() {
        val hasPerm = checkPermissions()
        val enabled = bluetoothAdapter?.isEnabled == true
        _uiState.update {
            it.copy(
                isHardwareSupported = bluetoothAdapter != null,
                isBluetoothEnabled = enabled,
                hasPermissions = hasPerm
            )
        }
        if (hasPerm && enabled) {
            refreshBondedDevices()
        }
    }

    @SuppressLint("MissingPermission")
    fun refreshBondedDevices() {
        if (!checkPermissions() || bluetoothAdapter == null || !bluetoothAdapter.isEnabled) return
        try {
            val bonded = bluetoothAdapter.bondedDevices.orEmpty().map { device ->
                DiscoveredMachine(
                    name = device.name?.takeIf { it.isNotBlank() } ?: "Paired Bluetooth Device",
                    address = device.address,
                    rssi = null,
                    isBonded = true,
                    kind = mapDeviceKind(device.type)
                )
            }.sortedByDescending { isLikelyCutterName(it.name) }
            _uiState.update { it.copy(bondedDevices = bonded) }
        } catch (se: SecurityException) {
            _uiState.update { it.copy(statusBanner = "Permission denied while reading paired devices.") }
        }
    }

    private val leScanCallback = object : ScanCallback() {
        @SuppressLint("MissingPermission")
        override fun onScanResult(callbackType: Int, result: ScanResult) {
            val device = result.device ?: return
            val name = try {
                device.name ?: result.scanRecord?.deviceName
            } catch (_: SecurityException) {
                null
            } ?: return
            if (name.isBlank()) return

            val entry = DiscoveredMachine(
                name = name,
                address = device.address,
                rssi = result.rssi,
                isBonded = try {
                    device.bondState == BluetoothDevice.BOND_BONDED
                } catch (_: SecurityException) {
                    false
                },
                kind = mapDeviceKind(
                    try {
                        device.type
                    } catch (_: SecurityException) {
                        BluetoothDevice.DEVICE_TYPE_LE
                    }
                )
            )
            _uiState.update { state ->
                val updated = state.discoveredDevices
                    .filterNot { it.address == entry.address }
                    .plus(entry)
                    .sortedWith(
                        compareByDescending<DiscoveredMachine> { isLikelyCutterName(it.name) }
                            .thenByDescending { it.rssi ?: -100 }
                    )
                state.copy(discoveredDevices = updated)
            }
        }

        override fun onScanFailed(errorCode: Int) {
            _uiState.update {
                it.copy(
                    isScanning = false,
                    statusBanner = "BLE scan failed (code $errorCode). Ensure Bluetooth is turned on."
                )
            }
        }
    }

    @SuppressLint("MissingPermission")
    fun startScan() {
        if (bluetoothAdapter == null) {
            _uiState.update { it.copy(statusBanner = "This device does not include a Bluetooth radio.") }
            return
        }
        if (!checkPermissions()) {
            _uiState.update { it.copy(statusBanner = "Grant Bluetooth permissions to scan nearby machines.") }
            return
        }
        if (!bluetoothAdapter.isEnabled) {
            _uiState.update { it.copy(statusBanner = "Enable Bluetooth first to discover cutting machines.") }
            return
        }

        refreshBondedDevices()
        val scanner = bluetoothAdapter.bluetoothLeScanner
        if (scanner == null) {
            _uiState.update { it.copy(statusBanner = "BLE scanner unavailable on this adapter.") }
            return
        }

        try {
            val settings = ScanSettings.Builder()
                .setScanMode(ScanSettings.SCAN_MODE_LOW_LATENCY)
                .build()
            scanner.startScan(null, settings, leScanCallback)
            _uiState.update { it.copy(isScanning = true, discoveredDevices = emptyList(), statusBanner = null) }

            scanTimeoutJob?.cancel()
            scanTimeoutJob = scope.launch {
                delay(12_000L)
                stopScan()
            }
        } catch (se: SecurityException) {
            _uiState.update { it.copy(isScanning = false, statusBanner = "Missing Bluetooth scan permission.") }
        }
    }

    @SuppressLint("MissingPermission")
    fun stopScan() {
        scanTimeoutJob?.cancel()
        if (!checkPermissions() || bluetoothAdapter?.isEnabled != true) {
            _uiState.update { it.copy(isScanning = false) }
            return
        }
        try {
            bluetoothAdapter.bluetoothLeScanner?.stopScan(leScanCallback)
        } catch (_: Exception) {
        }
        _uiState.update { it.copy(isScanning = false) }
    }

    @SuppressLint("MissingPermission")
    fun connect(machine: DiscoveredMachine, onConnected: (DiscoveredMachine) -> Unit = {}) {
        if (bluetoothAdapter == null || !checkPermissions()) return
        stopScan()
        disconnectInternal()
        _uiState.update {
            it.copy(
                connectionState = ConnectionState.Connecting(machine.name, machine.address),
                statusBanner = null
            )
        }

        scope.launch {
            try {
                val device = bluetoothAdapter.getRemoteDevice(machine.address)
                if (machine.kind == BluetoothDeviceKind.CLASSIC || machine.kind == BluetoothDeviceKind.DUAL) {
                    val connectedClassic = tryClassicSppConnect(device, machine)
                    if (connectedClassic) {
                        onConnected(machine)
                        return@launch
                    }
                }
                connectBleGatt(device, machine, onConnected)
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        connectionState = ConnectionState.Error(
                            e.message ?: "Failed to connect to ${machine.name}"
                        )
                    )
                }
            }
        }
    }

    @SuppressLint("MissingPermission")
    private fun tryClassicSppConnect(device: BluetoothDevice, machine: DiscoveredMachine): Boolean {
        return try {
            val socket = device.createRfcommSocketToServiceRecord(SPP_UUID)
            bluetoothAdapter?.cancelDiscovery()
            socket.connect()
            activeSocket = socket
            _uiState.update {
                it.copy(connectionState = ConnectionState.Connected(machine, "Classic SPP"))
            }
            true
        } catch (_: IOException) {
            try {
                activeSocket?.close()
            } catch (_: IOException) {
            }
            activeSocket = null
            false
        } catch (_: SecurityException) {
            false
        }
    }

    @SuppressLint("MissingPermission")
    private fun connectBleGatt(
        device: BluetoothDevice,
        machine: DiscoveredMachine,
        onConnected: (DiscoveredMachine) -> Unit
    ) {
        activeGatt = device.connectGatt(
            context,
            false,
            object : BluetoothGattCallback() {
                override fun onConnectionStateChange(gatt: BluetoothGatt, status: Int, newState: Int) {
                    if (status != BluetoothGatt.GATT_SUCCESS) {
                        gatt.close()
                        activeGatt = null
                        _uiState.update {
                            it.copy(
                                connectionState = ConnectionState.Error(
                                    "Could not open GATT session with ${machine.name} (status $status). Make sure the machine is powered on and within range."
                                )
                            )
                        }
                        return
                    }
                    if (newState == BluetoothProfile.STATE_CONNECTED) {
                        gatt.discoverServices()
                    } else if (newState == BluetoothProfile.STATE_DISCONNECTED) {
                        gatt.close()
                        activeGatt = null
                        writableCharacteristic = null
                        _uiState.update { it.copy(connectionState = ConnectionState.Disconnected) }
                    }
                }

                override fun onServicesDiscovered(gatt: BluetoothGatt, status: Int) {
                    if (status == BluetoothGatt.GATT_SUCCESS) {
                        writableCharacteristic = gatt.services
                            .flatMap { it.characteristics }
                            .firstOrNull { ch ->
                                val props = ch.properties
                                (props and BluetoothGattCharacteristic.PROPERTY_WRITE) != 0 ||
                                    (props and BluetoothGattCharacteristic.PROPERTY_WRITE_NO_RESPONSE) != 0
                            }
                        _uiState.update {
                            it.copy(connectionState = ConnectionState.Connected(machine, "BLE GATT"))
                        }
                        onConnected(machine)
                    } else {
                        _uiState.update {
                            it.copy(
                                connectionState = ConnectionState.Error("GATT service discovery failed ($status).")
                            )
                        }
                    }
                }
            },
            BluetoothDevice.TRANSPORT_LE
        )
    }

    fun disconnect() {
        cutStreamJob?.cancel()
        disconnectInternal()
        _uiState.update {
            it.copy(
                connectionState = ConnectionState.Disconnected,
                cutJobState = CutJobState.Idle
            )
        }
    }

    @SuppressLint("MissingPermission")
    private fun disconnectInternal() {
        try {
            activeSocket?.close()
        } catch (_: IOException) {
        }
        activeSocket = null

        try {
            activeGatt?.disconnect()
            activeGatt?.close()
        } catch (_: SecurityException) {
        }
        activeGatt = null
        writableCharacteristic = null
    }

    /**
     * Streams compiled GPGL/HPGL vector commands over the active Bluetooth RFCOMM socket
     * or BLE GATT writable characteristic, or runs a Virtual Path Preview when no hardware is attached.
     */
    @SuppressLint("MissingPermission")
    fun sendCutJob(
        job: CompiledCutJob,
        virtualPreviewIfDisconnected: Boolean = false,
        onComplete: (CutJobState.Completed) -> Unit = {}
    ) {
        val conn = _uiState.value.connectionState
        val isConnected = conn is ConnectionState.Connected
        if (!isConnected && !virtualPreviewIfDisconnected) {
            _uiState.update {
                it.copy(cutJobState = CutJobState.Failed("No cutting machine connected via Bluetooth."))
            }
            return
        }

        cutStreamJob?.cancel()
        isPaused = false
        val totalSegments = max(job.segments.size, 1)
        val machineLabel = if (conn is ConnectionState.Connected) conn.machine.name else "Virtual Mat Preview"
        val isVirtual = !isConnected

        _uiState.update { it.copy(cutJobState = CutJobState.Preparing(totalSegments)) }

        cutStreamJob = scope.launch {
            try {
                val totalCommands = max(job.commands.size, 1)
                val stepDelayMs = if (isVirtual) {
                    (job.estimatedSeconds * 1000L / totalCommands).coerceIn(14L, 55L)
                } else {
                    18L
                }

                for (i in job.commands.indices) {
                    if (!isActive) return@launch
                    while (isPaused && isActive) {
                        delay(120L)
                    }

                    val cmd = job.commands[i]
                    if (!isVirtual) {
                        transmitCommandBytes(cmd.toByteArray(Charsets.US_ASCII))
                    }

                    val progress = ((i + 1).toFloat() / totalCommands).coerceIn(0f, 1f)
                    val completedSegs = (progress * totalSegments).toInt().coerceIn(0, totalSegments)
                    _uiState.update {
                        it.copy(
                            cutJobState = CutJobState.Running(
                                progress = progress,
                                completedSegments = completedSegs,
                                totalSegments = totalSegments,
                                isVirtualPreview = isVirtual,
                                machineName = machineLabel
                            )
                        )
                    }
                    delay(stepDelayMs)
                }

                val done = CutJobState.Completed(
                    totalSegments = totalSegments,
                    totalLengthInches = job.totalCutInches,
                    isVirtualPreview = isVirtual,
                    machineName = machineLabel
                )
                _uiState.update { it.copy(cutJobState = done) }
                onComplete(done)
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        cutJobState = CutJobState.Failed(
                            e.message ?: "Transmission interrupted while cutting."
                        )
                    )
                }
            }
        }
    }

    @SuppressLint("MissingPermission")
    private fun transmitCommandBytes(bytes: ByteArray) {
        val socket = activeSocket
        if (socket != null && socket.isConnected) {
            socket.outputStream.write(bytes)
            socket.outputStream.flush()
            return
        }
        val gatt = activeGatt
        val ch = writableCharacteristic
        if (gatt != null && ch != null) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                gatt.writeCharacteristic(ch, bytes, BluetoothGattCharacteristic.WRITE_TYPE_DEFAULT)
            } else {
                @Suppress("DEPRECATION")
                ch.value = bytes
                @Suppress("DEPRECATION")
                gatt.writeCharacteristic(ch)
            }
            return
        }
        throw IOException("Bluetooth transport is connected but exposes no writable cutter channel.")
    }

    fun togglePauseCut() {
        val curr = _uiState.value.cutJobState
        if (curr is CutJobState.Running) {
            isPaused = true
            _uiState.update {
                it.copy(cutJobState = CutJobState.Paused(curr.progress, curr.isVirtualPreview))
            }
        } else if (curr is CutJobState.Paused) {
            isPaused = false
        }
    }

    fun abortCut() {
        cutStreamJob?.cancel()
        isPaused = false
        _uiState.update { it.copy(cutJobState = CutJobState.Idle) }
    }

    fun resetCutState() {
        _uiState.update { it.copy(cutJobState = CutJobState.Idle) }
    }

    fun release() {
        stopScan()
        cutStreamJob?.cancel()
        disconnectInternal()
        try {
            context.unregisterReceiver(adapterStateReceiver)
        } catch (_: IllegalArgumentException) {
        }
    }

    private fun mapDeviceKind(type: Int): BluetoothDeviceKind = when (type) {
        BluetoothDevice.DEVICE_TYPE_CLASSIC -> BluetoothDeviceKind.CLASSIC
        BluetoothDevice.DEVICE_TYPE_LE -> BluetoothDeviceKind.BLE
        BluetoothDevice.DEVICE_TYPE_DUAL -> BluetoothDeviceKind.DUAL
        else -> BluetoothDeviceKind.BLE
    }

    private fun isLikelyCutterName(name: String): Boolean {
        val n = name.lowercase()
        return listOf("explore air 2", "air 2", "cricut", "explore", "cutter", "plotter")
            .any { n.contains(it) }
    }

    companion object {
        private val SPP_UUID: UUID = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB")
    }
}
