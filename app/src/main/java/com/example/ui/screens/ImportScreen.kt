package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.FileOpen
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.DesignEntity
import com.example.ui.StudioViewModel
import com.example.ui.TraceDraft
import com.example.ui.components.SvgPreviewCanvas

@Composable
fun ImportScreen(
    allDesigns: List<DesignEntity>,
    traceDraft: TraceDraft?,
    viewModel: StudioViewModel,
    onOpenDesignInStudio: (DesignEntity) -> Unit,
    onNavigateToStudio: () -> Unit,
    modifier: Modifier = Modifier
) {
    val importedDesigns = remember(allDesigns) { allDesigns.filter { !it.isBuiltIn } }
    var showPasteSvgDialog by remember { mutableStateOf(false) }

    val customFileLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            viewModel.importCustomFile(uri) { importedSvg ->
                onOpenDesignInStudio(importedSvg)
            }
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            viewModel.startTracingPhoto(uri)
        }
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
                text = "Import SVG & PNG Designs",
                style = MaterialTheme.typography.headlineMedium
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Import vector .SVG files directly for layered cutting, or load .PNG graphics to trace clean silhouette cut paths.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Primary Import Actions
            ImportActionCard(
                icon = Icons.Default.FileOpen,
                badge = "SVG + PNG",
                title = "Import .SVG or .PNG File",
                subtitle = "Browse Downloads, Files, or Drive. SVGs open directly with editable layers; PNGs launch our on-device cut-path tracer.",
                buttonLabel = "Choose SVG / PNG File",
                testTag = "import_svg_button",
                onClick = {
                    customFileLauncher.launch(arrayOf("image/svg+xml", "image/png", "text/xml"))
                }
            )

            Spacer(modifier = Modifier.height(12.dp))

            ImportActionCard(
                icon = Icons.Default.AutoFixHigh,
                badge = "PNG / PHOTO",
                title = "Trace PNG or Photo from Gallery",
                subtitle = "Pick a PNG graphic, logo, or sketch with Android Photo Picker and convert it into editable vector cut contours.",
                buttonLabel = "Pick PNG / Image",
                testTag = "trace_photo_button",
                onClick = {
                    photoPickerLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                }
            )

            Spacer(modifier = Modifier.height(12.dp))

            ImportActionCard(
                icon = Icons.Default.Code,
                badge = "SVG XML",
                title = "Paste SVG Markup",
                subtitle = "Paste raw <svg> path code copied from your browser or vector editor.",
                buttonLabel = "Paste SVG Code",
                testTag = "paste_svg_button",
                onClick = { showPasteSvgDialog = true }
            )

            // Live PNG / Photo Tracer Workbench when an image is picked
            if (traceDraft != null) {
                BackHandler { viewModel.dismissTraceDraft() }
                Spacer(modifier = Modifier.height(18.dp))
                PhotoTraceWorkbench(
                    draft = traceDraft,
                    viewModel = viewModel,
                    onSavedAndOpen = onNavigateToStudio
                )
            }

            Spacer(modifier = Modifier.height(22.dp))

            Text(
                text = "My Imported & Traced Designs (${importedDesigns.size})",
                style = MaterialTheme.typography.titleLarge
            )
            Spacer(modifier = Modifier.height(10.dp))

            if (importedDesigns.isEmpty()) {
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("No Custom Imports Yet", style = MaterialTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            "Imported .SVG files and traced .PNG silhouettes will be saved locally here so you can edit and cut them anytime.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    importedDesigns.forEach { design ->
                        ImportedDesignRow(
                            design = design,
                            onOpenInStudio = { onOpenDesignInStudio(design) },
                            onDelete = { viewModel.deleteImportedDesign(design) }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }

    if (showPasteSvgDialog) {
        BackHandler { showPasteSvgDialog = false }
        PasteSvgDialog(
            onDismiss = { showPasteSvgDialog = false },
            onSave = { title, code ->
                viewModel.importRawSvgText(title, code) { entity ->
                    showPasteSvgDialog = false
                    onOpenDesignInStudio(entity)
                }
            }
        )
    }
}

@Composable
private fun ImportActionCard(
    icon: ImageVector,
    badge: String,
    title: String,
    subtitle: String,
    buttonLabel: String,
    testTag: String,
    onClick: () -> Unit
) {
    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, MaterialTheme.shapes.large)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f, fill = false))
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer
                    ) {
                        Text(
                            text = badge,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(10.dp))
                Button(
                    onClick = onClick,
                    modifier = Modifier.testTag(testTag),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp)
                ) {
                    Text(buttonLabel)
                }
            }
        }
    }
}

@Composable
private fun PhotoTraceWorkbench(
    draft: TraceDraft,
    viewModel: StudioViewModel,
    onSavedAndOpen: () -> Unit
) {
    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.5.dp, MaterialTheme.colorScheme.primary, MaterialTheme.shapes.large)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("PNG / Image Cut-Path Tracer", style = MaterialTheme.typography.titleLarge)
                TextButton(onClick = viewModel::dismissTraceDraft) {
                    Text("Cancel")
                }
            }

            OutlinedTextField(
                value = draft.title,
                onValueChange = { viewModel.updateTraceSettings(title = it) },
                label = { Text("Design Name") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .clip(MaterialTheme.shapes.medium)
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                contentAlignment = Alignment.Center
            ) {
                when {
                    draft.isTracing -> CircularProgressIndicator()
                    draft.error != null -> Text(draft.error, color = MaterialTheme.colorScheme.error)
                    draft.traceResult != null -> {
                        SvgPreviewCanvas(
                            svgContent = draft.traceResult.svgContent,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(12.dp)
                        )
                    }
                }
            }

            draft.traceResult?.let { res ->
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "${res.pathCount} traced cut contours (${res.width}×${res.height} grid)",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
            Text("Luminance Threshold: ${draft.threshold}", style = MaterialTheme.typography.bodyMedium)
            Slider(
                value = draft.threshold.toFloat(),
                onValueChange = { viewModel.updateTraceSettings(threshold = it.toInt()) },
                valueRange = 30f..225f
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Invert Silhouette (Light on Dark)", style = MaterialTheme.typography.bodyMedium)
                Switch(
                    checked = draft.invert,
                    onCheckedChange = { viewModel.updateTraceSettings(invert = it) }
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = { viewModel.saveTracedDesign(openInStudioImmediately = false) },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Save Only")
                }
                Button(
                    onClick = { viewModel.saveTracedDesign(openInStudioImmediately = true, onDone = onSavedAndOpen) },
                    enabled = draft.traceResult != null && !draft.isTracing,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("save_trace_open_studio_button")
                ) {
                    Text("Save & Edit")
                }
            }
        }
    }
}

@Composable
private fun ImportedDesignRow(
    design: DesignEntity,
    onOpenInStudio: () -> Unit,
    onDelete: () -> Unit
) {
    val formatLabel = if (design.category.equals("Traced", ignoreCase = true)) "PNG TRACED" else "SVG"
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
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
            ) {
                SvgPreviewCanvas(
                    svgContent = design.svgContent,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(6.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        design.title,
                        style = MaterialTheme.typography.titleSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            text = formatLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
                Text(
                    "${design.defaultWidthIn}\" × ${design.defaultHeightIn}\"",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = onOpenInStudio) {
                Icon(Icons.Default.OpenInNew, contentDescription = "Open in Studio")
            }
            IconButton(onClick = onDelete) {
                Icon(
                    Icons.Default.DeleteOutline,
                    contentDescription = "Delete imported design",
                    tint = MaterialTheme.colorScheme.secondary
                )
            }
        }
    }
}

@Composable
private fun PasteSvgDialog(
    onDismiss: () -> Unit,
    onSave: (String, String) -> Unit
) {
    var title by remember { mutableStateOf("Custom Star Emblem") }
    var code by remember {
        mutableStateOf(
            """<svg viewBox="0 0 100 100" xmlns="http://www.w3.org/2000/svg">
  <polygon id="Star" fill="#0D7C66" points="50,8 61,38 93,38 67,57 77,88 50,69 23,88 33,57 7,38 39,38"/>
</svg>"""
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Paste SVG Markup") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Design Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = code,
                    onValueChange = { code = it },
                    label = { Text("SVG Code (<svg>...</svg>)") },
                    minLines = 5,
                    maxLines = 8,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(onClick = { onSave(title, code) }) {
                Text("Import & Open")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
