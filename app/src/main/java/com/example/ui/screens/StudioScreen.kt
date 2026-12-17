package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Redo
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BluetoothConnected
import androidx.compose.material.icons.filled.BluetoothDisabled
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Flip
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Rotate90DegreesCw
import androidx.compose.material.icons.filled.Straighten
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bluetooth.BluetoothUiState
import com.example.data.local.StudioPreferences
import com.example.data.model.ConnectionState
import com.example.data.model.CutOperation
import com.example.data.model.StudioItem
import com.example.ui.StudioUiState
import com.example.ui.StudioViewModel
import com.example.ui.components.drawStudioItemOnMat
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MatGridTeal
import com.example.ui.theme.MatSurfaceDark
import com.example.ui.theme.MatSurfaceLight
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun StudioScreen(
    studioState: StudioUiState,
    preferences: StudioPreferences,
    bluetoothState: BluetoothUiState,
    viewModel: StudioViewModel,
    onNavigateToLibrary: () -> Unit,
    onNavigateToMachine: () -> Unit,
    modifier: Modifier = Modifier
) {
    var inspectorTab by remember { mutableIntStateOf(0) }
    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(modifier = Modifier.widthIn(max = 720.dp)) {
            // Top Studio Status & Action Bar
            StudioTopBar(
                studioState = studioState,
                preferences = preferences,
                bluetoothState = bluetoothState,
                viewModel = viewModel,
                onNavigateToMachine = onNavigateToMachine
            )

            Spacer(modifier = Modifier.height(12.dp))

            // 12x12 Interactive Craft Cutting Mat
            InteractiveCuttingMat(
                items = studioState.items,
                selectedItemId = studioState.selectedItemId,
                useMetric = preferences.useMetricUnits,
                snapToGrid = preferences.snapToGrid,
                onSelectItem = viewModel::selectItem,
                onBeginDrag = viewModel::beginDragSnapshot,
                onDragItem = viewModel::moveSelectedItemBy,
                onNavigateToLibrary = onNavigateToLibrary
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Quick Mat Actions Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = onNavigateToLibrary,
                        modifier = Modifier.testTag("studio_add_svg_button"),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Add SVG")
                    }
                    if (studioState.items.isNotEmpty()) {
                        TextButton(
                            onClick = viewModel::clearMat,
                            modifier = Modifier.testTag("clear_mat_button")
                        ) {
                            Text("Clear Mat")
                        }
                    }
                }

                Button(
                    onClick = viewModel::openMakeItSheet,
                    enabled = studioState.items.isNotEmpty(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.secondary,
                        contentColor = MaterialTheme.colorScheme.onSecondary
                    ),
                    modifier = Modifier.testTag("make_it_button"),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp)
                ) {
                    Icon(Icons.Default.ContentCut, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Make It", style = MaterialTheme.typography.labelLarge)
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Selected Item Inspector Dock
            val selected = studioState.selectedItem
            if (selected != null) {
                SelectedItemInspector(
                    item = selected,
                    useMetric = preferences.useMetricUnits,
                    activeTab = inspectorTab,
                    onTabSelected = { inspectorTab = it },
                    viewModel = viewModel
                )
            } else if (studioState.items.isNotEmpty()) {
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Tap any design on the cutting mat to resize, rotate, mirror, or edit layers.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun StudioTopBar(
    studioState: StudioUiState,
    preferences: StudioPreferences,
    bluetoothState: BluetoothUiState,
    viewModel: StudioViewModel,
    onNavigateToMachine: () -> Unit
) {
    val conn = bluetoothState.connectionState
    val isConnected = conn is ConnectionState.Connected

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Surface(
            onClick = onNavigateToMachine,
            shape = CircleShape,
            color = if (isConnected) {
                MaterialTheme.colorScheme.primaryContainer
            } else {
                MaterialTheme.colorScheme.surfaceVariant
            },
            modifier = Modifier.testTag("studio_machine_pill")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = if (isConnected) Icons.Default.BluetoothConnected else Icons.Default.BluetoothDisabled,
                    contentDescription = "Machine connection status",
                    tint = if (isConnected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isConnected) (conn as ConnectionState.Connected).machine.name else "Connect Explore Air 2",
                    style = MaterialTheme.typography.labelLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    color = if (isConnected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(
                onClick = viewModel::undo,
                enabled = studioState.canUndo,
                modifier = Modifier.testTag("undo_button")
            ) {
                Icon(Icons.AutoMirrored.Filled.Undo, contentDescription = "Undo")
            }
            IconButton(
                onClick = viewModel::redo,
                enabled = studioState.canRedo,
                modifier = Modifier.testTag("redo_button")
            ) {
                Icon(Icons.AutoMirrored.Filled.Redo, contentDescription = "Redo")
            }
            IconButton(
                onClick = viewModel::toggleSnapToGrid,
                modifier = Modifier.testTag("snap_grid_button")
            ) {
                Icon(
                    imageVector = Icons.Default.GridOn,
                    contentDescription = "Toggle grid snap",
                    tint = if (preferences.snapToGrid) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(
                onClick = viewModel::toggleUnits,
                modifier = Modifier.testTag("toggle_units_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Straighten,
                    contentDescription = if (preferences.useMetricUnits) "Switch to inches" else "Switch to millimeters",
                    tint = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

@Composable
private fun InteractiveCuttingMat(
    items: List<StudioItem>,
    selectedItemId: String?,
    useMetric: Boolean,
    snapToGrid: Boolean,
    onSelectItem: (String?) -> Unit,
    onBeginDrag: () -> Unit,
    onDragItem: (Float, Float, Boolean) -> Unit,
    onNavigateToLibrary: () -> Unit
) {
    val isDark = androidx.compose.foundation.isSystemInDarkTheme()
    val matSurfaceColor = if (isDark) MatSurfaceDark else MatSurfaceLight
    val matBorderColor = MaterialTheme.colorScheme.primary
    val selectionColor = MaterialTheme.colorScheme.secondary
    val textMeasurer: TextMeasurer = rememberTextMeasurer()
    val rulerLabelColor = MaterialTheme.colorScheme.onSurfaceVariant

    Surface(
        shape = MaterialTheme.shapes.large,
        tonalElevation = 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, MaterialTheme.shapes.large)
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (useMetric) "EXPLORE AIR 2 • 292 mm SAFE CUT" else "EXPLORE AIR 2 • 11.5\" SAFE CUT",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = if (snapToGrid) "SNAP: ON" else "SNAP: FREE",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(14.dp))
                    .background(matSurfaceColor)
            ) {
                val density = LocalDensity.current
                val boxWidthPx = with(density) { maxWidth.toPx() }
                val marginPx = with(density) { 22.dp.toPx() }
                val gridSizePx = (boxWidthPx - marginPx * 2f).coerceAtLeast(100f)
                val pxPerInch = gridSizePx / 12f

                val latestItems by remember(items) { mutableStateOf(items) }

                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("studio_cutting_mat_canvas")
                        .pointerInput(items) {
                            detectTapGestures { offset ->
                                val hit = hitTestStudioItem(
                                    items = latestItems,
                                    tapX = offset.x,
                                    tapY = offset.y,
                                    matOriginX = marginPx,
                                    matOriginY = marginPx,
                                    pxPerInch = pxPerInch
                                )
                                onSelectItem(hit?.instanceId)
                            }
                        }
                        .pointerInput(items, selectedItemId) {
                            detectDragGestures(
                                onDragStart = { startOffset ->
                                    val hit = hitTestStudioItem(
                                        items = latestItems,
                                        tapX = startOffset.x,
                                        tapY = startOffset.y,
                                        matOriginX = marginPx,
                                        matOriginY = marginPx,
                                        pxPerInch = pxPerInch
                                    )
                                    if (hit != null && hit.instanceId != selectedItemId) {
                                        onSelectItem(hit.instanceId)
                                    }
                                    onBeginDrag()
                                },
                                onDrag = { change, dragAmount ->
                                    change.consume()
                                    onDragItem(dragAmount.x / pxPerInch, dragAmount.y / pxPerInch, false)
                                },
                                onDragEnd = {
                                    onDragItem(0f, 0f, true)
                                }
                            )
                        }
                ) {
                    // Draw 12x12 grid lines (0.5" minor, 1" major)
                    for (step in 0..24) {
                        val pos = step * 0.5f * pxPerInch
                        val isMajor = step % 2 == 0
                        val lineAlpha = if (isMajor) 0.34f else 0.14f
                        val strokeW = if (isMajor) 1.5f else 0.9f
                        drawLine(
                            color = MatGridTeal.copy(alpha = lineAlpha),
                            start = Offset(marginPx + pos, marginPx),
                            end = Offset(marginPx + pos, marginPx + gridSizePx),
                            strokeWidth = strokeW
                        )
                        drawLine(
                            color = MatGridTeal.copy(alpha = lineAlpha),
                            start = Offset(marginPx, marginPx + pos),
                            end = Offset(marginPx + gridSizePx, marginPx + pos),
                            strokeWidth = strokeW
                        )
                    }

                    // Outer mat border (12x12) + 0.25" Explore Air 2 roller safe-cut zone (11.5x11.5)
                    drawRect(
                        color = matBorderColor.copy(alpha = 0.55f),
                        topLeft = Offset(marginPx, marginPx),
                        size = Size(gridSizePx, gridSizePx),
                        style = Stroke(width = 2.5f)
                    )
                    val safeInset = 0.25f * pxPerInch
                    drawRect(
                        color = selectionColor.copy(alpha = 0.35f),
                        topLeft = Offset(marginPx + safeInset, marginPx + safeInset),
                        size = Size(gridSizePx - safeInset * 2f, gridSizePx - safeInset * 2f),
                        style = Stroke(
                            width = 1.6f,
                            pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(10f, 8f))
                        )
                    )

                    // Ruler numbers every 2 inches
                    for (inch in 0..12 step 2) {
                        val label = if (useMetric) "${(inch * 25.4f).toInt()}" else "$inch"
                        val style = TextStyle(
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 9.sp,
                            color = rulerLabelColor
                        )
                        val measured = textMeasurer.measure(label, style)
                        val x = marginPx + inch * pxPerInch - measured.size.width / 2f
                        drawText(measured, topLeft = Offset(x, 4f))
                        val y = marginPx + inch * pxPerInch - measured.size.height / 2f
                        drawText(measured, topLeft = Offset(4f, y))
                    }

                    // Draw SVG items on mat
                    items.forEach { item ->
                        drawStudioItemOnMat(
                            item = item,
                            pxPerInch = pxPerInch,
                            matOriginX = marginPx,
                            matOriginY = marginPx,
                            isSelected = item.instanceId == selectedItemId,
                            selectionColor = selectionColor
                        )
                    }
                }

                if (items.isEmpty()) {
                    Column(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Cutting Mat is Empty",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Pick a free SVG from the library or import your own design.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(onClick = onNavigateToLibrary) {
                            Text("Browse Free SVGs")
                        }
                    }
                }
            }
        }
    }
}

private fun hitTestStudioItem(
    items: List<StudioItem>,
    tapX: Float,
    tapY: Float,
    matOriginX: Float,
    matOriginY: Float,
    pxPerInch: Float
): StudioItem? {
    for (item in items.asReversed()) {
        val cx = matOriginX + (item.xInches + item.widthInches / 2f) * pxPerInch
        val cy = matOriginY + (item.yInches + item.heightInches / 2f) * pxPerInch
        val rad = -item.rotationDegrees * (PI / 180.0)
        val dx = tapX - cx
        val dy = tapY - cy
        val localX = (dx * cos(rad) - dy * sin(rad)).toFloat()
        val localY = (dx * sin(rad) + dy * cos(rad)).toFloat()
        val halfW = (item.widthInches * pxPerInch) / 2f + 18f
        val halfH = (item.heightInches * pxPerInch) / 2f + 18f
        if (localX in -halfW..halfW && localY in -halfH..halfH) {
            return item
        }
    }
    return null
}

@Composable
private fun SelectedItemInspector(
    item: StudioItem,
    useMetric: Boolean,
    activeTab: Int,
    onTabSelected: (Int) -> Unit,
    viewModel: StudioViewModel
) {
    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, MaterialTheme.shapes.large)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = formatDimensions(item, useMetric),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Row {
                    IconButton(
                        onClick = viewModel::duplicateSelectedItem,
                        modifier = Modifier.testTag("duplicate_item_button")
                    ) {
                        Icon(Icons.Default.ContentCopy, contentDescription = "Duplicate design")
                    }
                    IconButton(
                        onClick = viewModel::removeSelectedItem,
                        modifier = Modifier.testTag("delete_item_button")
                    ) {
                        Icon(
                            Icons.Default.DeleteOutline,
                            contentDescription = "Remove from mat",
                            tint = MaterialTheme.colorScheme.secondary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("Size", "Rotate & Flip", "Layers (${item.parsedSvg.layers.size})", "Operation").forEachIndexed { idx, label ->
                    FilterChip(
                        selected = activeTab == idx,
                        onClick = { onTabSelected(idx) },
                        label = { Text(label) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            when (activeTab) {
                0 -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Width: ${formatLen(item.widthInches, useMetric)}", style = MaterialTheme.typography.bodyMedium)
                        IconButton(onClick = viewModel::toggleAspectLock) {
                            Icon(
                                imageVector = if (item.lockAspectRatio) Icons.Default.Lock else Icons.Default.LockOpen,
                                contentDescription = if (item.lockAspectRatio) "Aspect ratio locked" else "Aspect ratio unlocked",
                                tint = if (item.lockAspectRatio) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Slider(
                        value = item.widthInches,
                        onValueChange = { viewModel.updateSize(newWidth = it) },
                        valueRange = 0.75f..11.2f,
                        colors = SliderDefaults.colors(thumbColor = MaterialTheme.colorScheme.primary)
                    )
                    if (!item.lockAspectRatio) {
                        Text("Height: ${formatLen(item.heightInches, useMetric)}", style = MaterialTheme.typography.bodyMedium)
                        Slider(
                            value = item.heightInches,
                            onValueChange = { viewModel.updateSize(newHeight = it) },
                            valueRange = 0.75f..11.2f
                        )
                    }
                }

                1 -> {
                    Text(
                        text = "Rotation: ${item.rotationDegrees.toInt()}°",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Slider(
                        value = item.rotationDegrees,
                        onValueChange = viewModel::setRotation,
                        valueRange = 0f..359f
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(onClick = viewModel::rotateBy90, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Default.Rotate90DegreesCw, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("90°")
                        }
                        OutlinedButton(onClick = viewModel::toggleFlipHorizontal, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Default.Flip, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (item.flipHorizontal) "Mirrored" else "Flip H")
                        }
                        OutlinedButton(onClick = viewModel::toggleFlipVertical, modifier = Modifier.weight(1f)) {
                            Text(if (item.flipVertical) "Flipped V" else "Flip V")
                        }
                    }
                }

                2 -> {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        item.parsedSvg.layers.forEach { layer ->
                            val isHidden = layer.index in item.hiddenLayerIndices
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
                                    .clickable { viewModel.toggleLayerVisibility(layer.index) }
                                    .padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(14.dp)
                                            .clip(CircleShape)
                                            .background(
                                                if (layer.fillColor != Color.Transparent) layer.fillColor
                                                else (layer.strokeColor ?: MaterialTheme.colorScheme.primary)
                                            )
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = layer.name,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = if (isHidden) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                IconButton(onClick = { viewModel.toggleLayerVisibility(layer.index) }) {
                                    Icon(
                                        imageVector = if (isHidden) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                        contentDescription = if (isHidden) "Show layer" else "Hide layer"
                                    )
                                }
                            }
                        }
                    }
                }

                3 -> {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CutOperation.entries.forEach { op ->
                            FilterChip(
                                selected = item.operation == op,
                                onClick = { viewModel.setOperation(op) },
                                leadingIcon = {
                                    Icon(Icons.Default.Layers, contentDescription = null, modifier = Modifier.size(16.dp))
                                },
                                label = { Text("${op.label} (${op.clampHint})") }
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text("Vinyl / Material Preview Tint", style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        val swatches = listOf<Color?>(
                            null,
                            Color(0xFF0D7C66),
                            Color(0xFFD95D39),
                            Color(0xFF191D1B),
                            Color(0xFFC2842D),
                            Color(0xFF3E63DD),
                            Color(0xFFC94A82)
                        )
                        swatches.forEach { swatch ->
                            val isChosen = item.tintOverride == swatch
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .clickable { viewModel.setTintOverride(swatch) }
                                    .padding(6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(CircleShape)
                                        .background(swatch ?: MaterialTheme.colorScheme.surfaceVariant)
                                        .border(
                                            width = if (isChosen) 3.dp else 1.dp,
                                            color = if (isChosen) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                                            shape = CircleShape
                                        )
                                ) {
                                    if (swatch == null) {
                                        Text(
                                            text = "Orig",
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.align(Alignment.Center)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun formatLen(inches: Float, useMetric: Boolean): String {
    return if (useMetric) {
        "${(inches * 25.4f).toInt()} mm"
    } else {
        String.format(java.util.Locale.US, "%.2f\"", inches)
    }
}

private fun formatDimensions(item: StudioItem, useMetric: Boolean): String {
    val w = formatLen(item.widthInches, useMetric)
    val h = formatLen(item.heightInches, useMetric)
    return "$w × $h  •  ${item.operation.shortLabel}  •  ${item.rotationDegrees.toInt()}°"
}
