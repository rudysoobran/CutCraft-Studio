package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BluetoothConnected
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.bluetooth.BluetoothUiState
import com.example.data.model.ConnectionState
import com.example.data.model.CutJobState
import com.example.data.model.MatSize
import com.example.data.repository.MaterialPresets
import com.example.svg.CompiledCutJob
import com.example.ui.StudioUiState
import com.example.ui.StudioViewModel
import com.example.ui.theme.CutPathCoral
import com.example.ui.theme.MatGridTeal
import com.example.ui.theme.MatSurfaceDark
import com.example.ui.theme.MatSurfaceLight
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MakeItSheet(
    studioState: StudioUiState,
    bluetoothState: BluetoothUiState,
    viewModel: StudioViewModel,
    onConnectMachineClick: () -> Unit
) {
    BackHandler { viewModel.closeMakeItSheet() }

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val job = studioState.compiledCutJob
    val cutState = bluetoothState.cutJobState
    val isConnected = bluetoothState.connectionState is ConnectionState.Connected
    val mat = studioState.selectedMaterial

    ModalBottomSheet(
        onDismissRequest = { viewModel.closeMakeItSheet() },
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Explore Air 2 • Make It", style = MaterialTheme.typography.headlineSmall)
                    Text(
                        text = if (isConnected) {
                            "Ready on ${(bluetoothState.connectionState as ConnectionState.Connected).machine.name}"
                        } else {
                            "No Explore Air 2 paired • Virtual Blade Preview ready"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isConnected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = { viewModel.closeMakeItSheet() }) {
                    Icon(Icons.Default.Close, contentDescription = "Close Make It sheet")
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Smart Set Dial Reminder Callout (Signature Explore Air 2 Hardware Control)
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.Tune,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Set Smart Set Dial → ${mat.dialPosition.label}",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = "Load ${mat.bladeType.displayName} in ${mat.bladeType.clampSlot} • ${mat.pressureGrams}g Force",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Animated Toolpath Preview Mat
            if (job != null) {
                ToolpathPreviewMat(
                    job = job,
                    cutState = cutState
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Job Telemetry Summary
            if (job != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MetricBadge("Cut Path", String.format(Locale.US, "%.1f\"", job.totalCutInches), Modifier.weight(1f))
                    MetricBadge(
                        if (job.fastModeEnabled) "Fast 2× Est." else "Est. Time",
                        "${job.estimatedSeconds}s",
                        Modifier.weight(1f)
                    )
                    MetricBadge("GPGL Cmds", "${job.commands.size}", Modifier.weight(1f))
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Mat Size Selector (12x12 Standard vs 12x24 Long)
            Text("1. Cutting Mat Size", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MatSize.entries.forEach { sizeOption ->
                    FilterChip(
                        selected = studioState.matSize == sizeOption,
                        onClick = { viewModel.setMatSize(sizeOption) },
                        label = { Text(sizeOption.label) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Material Preset Selector
            Text("2. Select Material & Blade Force", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MaterialPresets.all.forEach { preset ->
                    FilterChip(
                        selected = studioState.selectedMaterial.id == preset.id,
                        onClick = { viewModel.selectMaterial(preset) },
                        label = { Text(preset.name.substringBefore(" (")) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(16.dp)
                            .clip(CircleShape)
                            .background(Color(mat.swatchHex))
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "${mat.bladeType.clampSlot}: ${mat.bladeType.displayName} (${mat.bladeType.housingColor}) • ${mat.pressureGrams}g • ${mat.multiPass}× Pass",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Fast Mode, Mirror & Copies Controls
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, MaterialTheme.shapes.medium)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Default.Speed,
                                contentDescription = null,
                                tint = if (mat.supportsFastMode) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text("2× Fast Mode (Explore Air 2)", style = MaterialTheme.typography.titleSmall)
                                Text(
                                    text = if (mat.supportsFastMode) {
                                        "Cuts & writes up to 2× faster on Vinyl, Iron-On & Cardstock"
                                    } else {
                                        "Unavailable for heavy/intricate ${mat.category} materials"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Switch(
                            checked = studioState.fastMode && mat.supportsFastMode,
                            enabled = mat.supportsFastMode,
                            onCheckedChange = viewModel::setFastMode,
                            modifier = Modifier.testTag("fast_mode_switch")
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Mirror Mat (For Iron-On HTV)", style = MaterialTheme.typography.titleSmall)
                            Text(
                                text = if (mat.recommendMirror) "Recommended ON for ${mat.name}" else "Flips cut geometry horizontally",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = studioState.mirrorForHtv,
                            onCheckedChange = viewModel::setMirrorForHtv,
                            modifier = Modifier.testTag("mirror_htv_switch")
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Project Copies", style = MaterialTheme.typography.titleSmall)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = { viewModel.setCopiesCount(studioState.copiesCount - 1) },
                                enabled = studioState.copiesCount > 1
                            ) {
                                Icon(Icons.Default.Remove, contentDescription = "Decrease copies")
                            }
                            Text(
                                text = "${studioState.copiesCount}",
                                style = MaterialTheme.typography.titleMedium,
                                modifier = Modifier.padding(horizontal = 8.dp)
                            )
                            IconButton(
                                onClick = { viewModel.setCopiesCount(studioState.copiesCount + 1) },
                                enabled = studioState.copiesCount < 12
                            ) {
                                Icon(Icons.Default.Add, contentDescription = "Increase copies")
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Active Cut Job Progress / Action Controls
            when (cutState) {
                is CutJobState.Idle -> {
                    if (isConnected) {
                        Button(
                            onClick = { viewModel.startCut(virtualPreview = false) },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("send_cut_bluetooth_button"),
                            contentPadding = PaddingValues(vertical = 14.dp)
                        ) {
                            Icon(Icons.Default.ContentCut, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Send Cut to Explore Air 2")
                        }
                    } else {
                        Button(
                            onClick = { viewModel.startCut(virtualPreview = true) },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("virtual_path_preview_button"),
                            contentPadding = PaddingValues(vertical = 14.dp)
                        ) {
                            Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Run Virtual Blade Path Preview")
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedButton(
                            onClick = {
                                viewModel.closeMakeItSheet()
                                onConnectMachineClick()
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.BluetoothConnected, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Pair Explore Air 2 via Bluetooth")
                        }
                    }
                }

                is CutJobState.Preparing -> {
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Preparing ${cutState.totalSegments} vector segments...", style = MaterialTheme.typography.bodySmall)
                }

                is CutJobState.Running, is CutJobState.Paused -> {
                    val progress = if (cutState is CutJobState.Running) cutState.progress else (cutState as CutJobState.Paused).progress
                    val paused = cutState is CutJobState.Paused
                    val isVirtual = if (cutState is CutJobState.Running) cutState.isVirtualPreview else (cutState as CutJobState.Paused).isVirtualPreview
                    Text(
                        text = (if (isVirtual) "Virtual Blade Preview" else "Cutting on Explore Air 2") +
                            " • ${(progress * 100).toInt()}%" +
                            if (paused) " (Paused)" else "",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp))
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = { viewModel.bluetoothManager.togglePauseCut() },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                if (paused) Icons.Default.PlayArrow else Icons.Default.Pause,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (paused) "Resume" else "Pause")
                        }
                        Button(
                            onClick = { viewModel.bluetoothManager.abortCut() },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Stop, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Stop")
                        }
                    }
                }

                is CutJobState.Completed -> {
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (cutState.isVirtualPreview) "Virtual Path Verified!" else "Cut Complete!",
                                    style = MaterialTheme.typography.titleSmall
                                )
                                Text(
                                    text = "Processed ${cutState.totalSegments} segments (${String.format(Locale.US, "%.1f", cutState.totalLengthInches)}\") on ${cutState.machineName}.",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                            TextButton(onClick = { viewModel.bluetoothManager.resetCutState() }) {
                                Text("Again")
                            }
                        }
                    }
                }

                is CutJobState.Failed -> {
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text("Cut Interrupted", style = MaterialTheme.typography.titleSmall)
                            Text(cutState.reason, style = MaterialTheme.typography.bodySmall)
                            Spacer(modifier = Modifier.height(6.dp))
                            TextButton(onClick = { viewModel.bluetoothManager.resetCutState() }) {
                                Text("Dismiss")
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun ToolpathPreviewMat(
    job: CompiledCutJob,
    cutState: CutJobState
) {
    val isDark = androidx.compose.foundation.isSystemInDarkTheme()
    val matColor = if (isDark) MatSurfaceDark else MatSurfaceLight
    val activeLimit = when (cutState) {
        is CutJobState.Running -> cutState.completedSegments
        is CutJobState.Paused -> (cutState.progress * job.segments.size).toInt()
        is CutJobState.Completed -> job.segments.size
        else -> 0
    }
    val aspect = if (job.matSize == MatSize.MAT_12X24) 0.72f else 1.25f

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(aspect)
            .clip(MaterialTheme.shapes.medium)
            .background(matColor)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, MaterialTheme.shapes.medium)
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp)
        ) {
            val matWIn = job.matSize.widthInches
            val matHIn = job.matSize.heightInches
            val pxPerInch = minOf(size.width / matWIn, size.height / matHIn)
            val drawnW = matWIn * pxPerInch
            val drawnH = matHIn * pxPerInch
            val originX = (size.width - drawnW) / 2f
            val originY = (size.height - drawnH) / 2f

            // Subtle 1-inch grid
            for (ix in 0..matWIn.toInt()) {
                val x = originX + ix * pxPerInch
                drawLine(
                    color = MatGridTeal.copy(alpha = 0.22f),
                    start = Offset(x, originY),
                    end = Offset(x, originY + drawnH),
                    strokeWidth = 1f
                )
            }
            for (iy in 0..matHIn.toInt()) {
                val y = originY + iy * pxPerInch
                drawLine(
                    color = MatGridTeal.copy(alpha = 0.22f),
                    start = Offset(originX, y),
                    end = Offset(originX + drawnW, y),
                    strokeWidth = 1f
                )
            }

            // Draw compiled cut segments
            job.segments.forEachIndexed { idx, seg ->
                val p1 = Offset(originX + seg.start.x * pxPerInch, originY + seg.start.y * pxPerInch)
                val p2 = Offset(originX + seg.end.x * pxPerInch, originY + seg.end.y * pxPerInch)
                if (seg.isTravel) {
                    drawLine(
                        color = MatGridTeal.copy(alpha = 0.35f),
                        start = p1,
                        end = p2,
                        strokeWidth = 1.2f,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f))
                    )
                } else {
                    val alreadyCut = activeLimit > 0 && idx <= activeLimit
                    drawLine(
                        color = if (alreadyCut) CutPathCoral else Color(0xFF191D1B).copy(alpha = 0.72f),
                        start = p1,
                        end = p2,
                        strokeWidth = if (alreadyCut) 3.2f else 2.2f,
                        cap = StrokeCap.Round
                    )
                }
            }

            // Draw active blade head marker
            if (activeLimit in 1..job.segments.size) {
                val head = job.segments[(activeLimit - 1).coerceIn(0, job.segments.lastIndex)].end
                val headPos = Offset(originX + head.x * pxPerInch, originY + head.y * pxPerInch)
                drawCircle(color = CutPathCoral.copy(alpha = 0.28f), radius = 16f, center = headPos)
                drawCircle(color = CutPathCoral, radius = 7f, center = headPos)
            }
        }
    }
}

@Composable
private fun MetricBadge(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.surfaceVariant,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, style = MaterialTheme.typography.titleSmall)
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
