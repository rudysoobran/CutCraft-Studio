package com.example.ui.screens

import android.bluetooth.BluetoothAdapter
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.BluetoothConnected
import androidx.compose.material.icons.filled.BluetoothDisabled
import androidx.compose.material.icons.filled.BluetoothSearching
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.bluetooth.BluetoothUiState
import com.example.data.local.CutHistoryEntity
import com.example.data.model.ConnectionState
import com.example.data.model.DiscoveredMachine
import com.example.ui.StudioViewModel
import com.example.ui.components.QrCodeEncoder
import com.example.ui.components.QrCodeView
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun MachineScreen(
    bluetoothState: BluetoothUiState,
    cutHistory: List<CutHistoryEntity>,
    viewModel: StudioViewModel,
    onOpenQrTab: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val btManager = viewModel.bluetoothManager

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        val allGranted = results.values.all { it }
        btManager.onPermissionsResult(allGranted)
        if (allGranted) {
            btManager.startScan()
        }
    }

    val enableBtLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) {
        btManager.refreshState()
    }

    LaunchedEffect(Unit) {
        btManager.refreshState()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(modifier = Modifier.widthIn(max = 720.dp)) {
            Text(
                text = "Cricut Explore Air 2",
                style = MaterialTheme.typography.headlineMedium
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Wireless Bluetooth pairing & cut streaming for your Explore Air 2 dual-carriage cutter.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Explore Air 2 Hardware Profile Card
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Explore Air 2 Quick Specs", style = MaterialTheme.typography.titleSmall)
                    Text(
                        "• Bluetooth Name: Explore Air 2-XXXX (PIN: 0000 if prompted in Android Settings)",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(
                        "• Dual Clamps: Clamp A (Pens / Scoring Stylus) • Clamp B (Fine-Point / Deep-Point / Bonded-Fabric)",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(
                        "• Cut Area: 11.5\" × 11.5\" (Standard Mat) or 11.5\" × 23.5\" (Long Mat) • Max Thickness: 1.5 mm",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Primary Bluetooth Connection Status Card
            ConnectionHeroCard(
                state = bluetoothState,
                onRequestPermissions = {
                    permissionLauncher.launch(btManager.requiredPermissions())
                },
                onEnableBluetooth = {
                    enableBtLauncher.launch(Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE))
                },
                onStartScan = {
                    if (btManager.checkPermissions()) {
                        btManager.startScan()
                    } else {
                        permissionLauncher.launch(btManager.requiredPermissions())
                    }
                },
                onStopScan = { btManager.stopScan() },
                onDisconnect = { btManager.disconnect() }
            )

            bluetoothState.statusBanner?.let { msg ->
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.tertiaryContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = msg,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            if (bluetoothState.connectionState is ConnectionState.Error) {
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = bluetoothState.connectionState.message,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            // Paired & Nearby Machines
            if (bluetoothState.isHardwareSupported && bluetoothState.hasPermissions && bluetoothState.isBluetoothEnabled) {
                Spacer(modifier = Modifier.height(20.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Paired Machines (${bluetoothState.bondedDevices.size})", style = MaterialTheme.typography.titleMedium)
                    OutlinedButton(
                        onClick = { btManager.refreshBondedDevices() },
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Refresh")
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                if (bluetoothState.bondedDevices.isEmpty()) {
                    EmptyDeviceHint(
                        "No paired Bluetooth cutters found in Android Settings. Power on your machine and tap Scan Nearby below, or pair it in Android Bluetooth Settings."
                    )
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        bluetoothState.bondedDevices.forEach { machine ->
                            MachineDeviceRow(
                                machine = machine,
                                connectionState = bluetoothState.connectionState,
                                onConnect = { viewModel.connectToMachine(machine) },
                                onDisconnect = { btManager.disconnect() }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))
                Text(
                    "Nearby BLE Devices (${bluetoothState.discoveredDevices.size})",
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(modifier = Modifier.height(8.dp))
                if (bluetoothState.discoveredDevices.isEmpty()) {
                    EmptyDeviceHint(
                        if (bluetoothState.isScanning) {
                            "Scanning for nearby BLE cutting machines..."
                        } else {
                            "Tap 'Scan Nearby Cutters' above to discover BLE-enabled cutters within range."
                        }
                    )
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        bluetoothState.discoveredDevices.forEach { machine ->
                            MachineDeviceRow(
                                machine = machine,
                                connectionState = bluetoothState.connectionState,
                                onConnect = { viewModel.connectToMachine(machine) },
                                onDisconnect = { btManager.disconnect() }
                            )
                        }
                    }
                }
            }

            // Recent Cut History Log
            Spacer(modifier = Modifier.height(24.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.History, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Recent Cut Log (${cutHistory.size})", style = MaterialTheme.typography.titleLarge)
            }
            Spacer(modifier = Modifier.height(10.dp))

            if (cutHistory.isEmpty()) {
                EmptyDeviceHint("No cut jobs logged yet. Open Studio and tap Make It to preview or send your first cut.")
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    cutHistory.forEach { entry ->
                        CutHistoryCard(entry)
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
            ApkDownloadQrCard(
                onCopied = { viewModel.showMessage("Copied APK link to clipboard") },
                onOpenQrTab = onOpenQrTab
            )

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun ApkDownloadQrCard(
    onCopied: () -> Unit,
    onOpenQrTab: () -> Unit
) {
    val repoUrl = QrCodeEncoder.DEFAULT_APK_REPO_URL
    val releasesUrl = "$repoUrl/releases"
    var qrUrl by remember { mutableStateOf(repoUrl) }
    val clipboard = LocalClipboardManager.current
    val context = LocalContext.current

    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, MaterialTheme.shapes.large)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.QrCode2, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.width(8.dp))
                Text("APK Download QR Code", style = MaterialTheme.typography.titleLarge)
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Scan from your phone to open the CutCraft Studio GitHub repository or APK releases.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(12.dp))

            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                QrCodeView(
                    content = qrUrl,
                    modifier = Modifier
                        .size(196.dp)
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, MaterialTheme.shapes.medium)
                        .testTag("apk_download_qr_code")
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = qrUrl == repoUrl,
                    onClick = { qrUrl = repoUrl },
                    label = { Text("GitHub Repo") }
                )
                FilterChip(
                    selected = qrUrl == releasesUrl,
                    onClick = { qrUrl = releasesUrl },
                    label = { Text("APK Releases") }
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = qrUrl,
                onValueChange = { qrUrl = it },
                label = { Text("Download / Repo URL") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("apk_qr_url_input")
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        clipboard.setText(AnnotatedString(qrUrl))
                        onCopied()
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Copy Link")
                }
                Button(
                    onClick = {
                        runCatching {
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(qrUrl)))
                        }
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Open Link")
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedButton(
                onClick = onOpenQrTab,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("machine_open_qr_tab_button")
            ) {
                Icon(Icons.Default.QrCode2, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Open Full-Screen QR Tab")
            }
        }
    }
}

@Composable
private fun ConnectionHeroCard(
    state: BluetoothUiState,
    onRequestPermissions: () -> Unit,
    onEnableBluetooth: () -> Unit,
    onStartScan: () -> Unit,
    onStopScan: () -> Unit,
    onDisconnect: () -> Unit
) {
    val conn = state.connectionState
    val isConnected = conn is ConnectionState.Connected

    Surface(
        shape = MaterialTheme.shapes.large,
        color = if (isConnected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .border(
                1.dp,
                if (isConnected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                MaterialTheme.shapes.large
            )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(
                            if (isConnected) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.surfaceVariant
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = when {
                            !state.isHardwareSupported || !state.isBluetoothEnabled -> Icons.Default.BluetoothDisabled
                            isConnected -> Icons.Default.BluetoothConnected
                            state.isScanning -> Icons.Default.BluetoothSearching
                            else -> Icons.Default.Bluetooth
                        },
                        contentDescription = null,
                        tint = if (isConnected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary
                    )
                }
                Spacer(modifier = Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = when {
                            !state.isHardwareSupported -> "No Bluetooth Radio Detected"
                            !state.hasPermissions -> "Bluetooth Permission Required"
                            !state.isBluetoothEnabled -> "Bluetooth is Turned Off"
                            conn is ConnectionState.Connecting -> "Connecting to ${conn.deviceName}..."
                            conn is ConnectionState.Connected -> "Connected: ${conn.machine.name}"
                            state.isScanning -> "Scanning Nearby Machines..."
                            else -> "Ready to Pair Machine"
                        },
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = when {
                            !state.isHardwareSupported -> "You can still design, import SVGs, and run Virtual Path Previews in Make It."
                            !state.hasPermissions -> "Grant Bluetooth Scan & Connect access to discover nearby cutting machines."
                            !state.isBluetoothEnabled -> "Turn on Bluetooth to pair with your cutting machine."
                            conn is ConnectionState.Connected -> "${conn.protocol} • ${conn.machine.address}"
                            else -> "Supports Classic RFCOMM SPP and BLE GATT cutting devices."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            when {
                !state.isHardwareSupported -> Unit
                !state.hasPermissions -> {
                    Button(
                        onClick = onRequestPermissions,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("grant_bluetooth_permission_button")
                    ) {
                        Text("Grant Bluetooth Access")
                    }
                }
                !state.isBluetoothEnabled -> {
                    Button(
                        onClick = onEnableBluetooth,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("enable_bluetooth_button")
                    ) {
                        Text("Enable Bluetooth")
                    }
                }
                isConnected -> {
                    OutlinedButton(
                        onClick = onDisconnect,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Disconnect Machine")
                    }
                }
                else -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = if (state.isScanning) onStopScan else onStartScan,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("scan_bluetooth_button")
                        ) {
                            if (state.isScanning) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    strokeWidth = 2.dp,
                                    color = MaterialTheme.colorScheme.onPrimary
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Stop Scan")
                            } else {
                                Icon(Icons.Default.BluetoothSearching, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Scan Nearby Cutters")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MachineDeviceRow(
    machine: DiscoveredMachine,
    connectionState: ConnectionState,
    onConnect: () -> Unit,
    onDisconnect: () -> Unit
) {
    val isThisConnected = connectionState is ConnectionState.Connected && connectionState.machine.address == machine.address
    val isThisConnecting = connectionState is ConnectionState.Connecting && connectionState.address == machine.address

    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, MaterialTheme.shapes.medium)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = machine.name,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                val rssiPart = machine.rssi?.let { " • ${it} dBm" } ?: ""
                Text(
                    text = "${machine.kind.name} • ${machine.address}$rssiPart",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            when {
                isThisConnected -> {
                    OutlinedButton(onClick = onDisconnect) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Connected")
                    }
                }
                isThisConnecting -> {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
                }
                else -> {
                    Button(onClick = onConnect) {
                        Text("Connect")
                    }
                }
            }
        }
    }
}

@Composable
private fun CutHistoryCard(entry: CutHistoryEntity) {
    val dateStr = SimpleDateFormat("MMM d, h:mm a", Locale.getDefault()).format(Date(entry.timestamp))
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, MaterialTheme.shapes.medium)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = entry.designTitle,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${entry.materialName} • ${entry.pressureGrams}g • ${entry.copies}×",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${entry.machineName} • $dateStr",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Surface(
                shape = MaterialTheme.shapes.small,
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Text(
                    text = String.format(Locale.US, "%.1f\"", entry.pathLengthInches),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                )
            }
        }
    }
}

@Composable
private fun EmptyDeviceHint(text: String) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(14.dp)
        )
    }
}
