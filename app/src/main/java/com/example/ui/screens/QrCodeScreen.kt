package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.components.QrCodeEncoder
import com.example.ui.components.QrCodeView
import com.example.ui.theme.JetBrainsMonoFontFamily

@Composable
fun QrCodeScreen(
    onCopied: () -> Unit,
    modifier: Modifier = Modifier
) {
    val releasesUrl = QrCodeEncoder.DEFAULT_APK_RELEASES_URL
    val repoUrl = QrCodeEncoder.DEFAULT_APK_REPO_URL

    var activeUrl by rememberSaveable { mutableStateOf(releasesUrl) }
    var isFullScreenDialog by rememberSaveable { mutableStateOf(false) }
    var showEditUrlDialog by rememberSaveable { mutableStateOf(false) }
    var draftUrl by rememberSaveable { mutableStateOf(releasesUrl) }

    val clipboard = LocalClipboardManager.current
    val context = LocalContext.current

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        val isWideLandscape = maxWidth >= 620.dp && maxWidth > maxHeight

        if (isWideLandscape) {
            val qrSize = minOf(maxHeight - 24.dp, maxWidth * 0.52f).coerceAtLeast(220.dp)
            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(24.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    QrCardCanvas(
                        url = activeUrl,
                        size = qrSize,
                        onExpandFullScreen = { isFullScreenDialog = true }
                    )
                }

                Column(
                    modifier = Modifier
                        .weight(0.9f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    QrControlsHeader(
                        onExpandFullScreen = { isFullScreenDialog = true }
                    )
                    QrPresetAndUrlSection(
                        activeUrl = activeUrl,
                        releasesUrl = releasesUrl,
                        repoUrl = repoUrl,
                        onSelectUrl = { activeUrl = it },
                        onEditCustomUrl = {
                            draftUrl = activeUrl
                            showEditUrlDialog = true
                        },
                        onCopy = {
                            clipboard.setText(AnnotatedString(activeUrl))
                            onCopied()
                        },
                        onOpen = {
                            runCatching {
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(activeUrl)))
                            }
                        }
                    )
                }
            }
        } else {
            val qrSize = minOf(maxWidth - 16.dp, maxHeight * 0.54f).coerceAtLeast(200.dp)
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                QrControlsHeader(
                    onExpandFullScreen = { isFullScreenDialog = true }
                )

                Spacer(modifier = Modifier.height(12.dp))

                QrCardCanvas(
                    url = activeUrl,
                    size = qrSize,
                    onExpandFullScreen = { isFullScreenDialog = true }
                )

                Spacer(modifier = Modifier.height(14.dp))

                QrPresetAndUrlSection(
                    activeUrl = activeUrl,
                    releasesUrl = releasesUrl,
                    repoUrl = repoUrl,
                    onSelectUrl = { activeUrl = it },
                    onEditCustomUrl = {
                        draftUrl = activeUrl
                        showEditUrlDialog = true
                    },
                    onCopy = {
                        clipboard.setText(AnnotatedString(activeUrl))
                        onCopied()
                    },
                    onOpen = {
                        runCatching {
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(activeUrl)))
                        }
                    }
                )
            }
        }
    }

    if (isFullScreenDialog) {
        Dialog(
            onDismissRequest = { isFullScreenDialog = false },
            properties = DialogProperties(
                usePlatformDefaultWidth = false,
                decorFitsSystemWindows = false
            )
        ) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.White)
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(16.dp)
            ) {
                val fullQrSize = minOf(maxWidth, maxHeight - 130.dp).coerceAtLeast(220.dp)

                IconButton(
                    onClick = { isFullScreenDialog = false },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .testTag("qr_fullscreen_close_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Exit full screen QR code",
                        tint = Color(0xFF191D1B)
                    )
                }

                Column(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    QrCodeView(
                        content = activeUrl,
                        margin = 2,
                        modifier = Modifier
                            .size(fullQrSize)
                            .testTag("qr_fullscreen_canvas")
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = if (activeUrl == releasesUrl) "CutCraft Studio • Debug APK Releases" else "CutCraft Studio",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color(0xFF191D1B),
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = activeUrl,
                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFontFamily),
                        color = Color(0xFF475569),
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }

    if (showEditUrlDialog) {
        AlertDialog(
            onDismissRequest = { showEditUrlDialog = false },
            title = { Text("Edit QR Destination URL") },
            text = {
                OutlinedTextField(
                    value = draftUrl,
                    onValueChange = { draftUrl = it },
                    label = { Text("URL to encode") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("qr_custom_url_input")
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val cleaned = draftUrl.trim()
                        if (cleaned.isNotEmpty()) {
                            activeUrl = cleaned
                        }
                        showEditUrlDialog = false
                    }
                ) {
                    Text("Update QR")
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditUrlDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun QrControlsHeader(
    onExpandFullScreen: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Icon(
                imageVector = Icons.Default.QrCode2,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(
                    text = "APK Download QR",
                    style = MaterialTheme.typography.headlineSmall
                )
                Text(
                    text = "Tap the QR code for edge-to-edge white display",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        OutlinedButton(
            onClick = onExpandFullScreen,
            modifier = Modifier.testTag("qr_fullscreen_button")
        ) {
            Icon(
                imageVector = Icons.Default.Fullscreen,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text("Full Screen")
        }
    }
}

@Composable
private fun QrCardCanvas(
    url: String,
    size: androidx.compose.ui.unit.Dp,
    onExpandFullScreen: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = Color.White,
        tonalElevation = 2.dp,
        shadowElevation = 2.dp,
        modifier = Modifier
            .size(size)
            .clip(RoundedCornerShape(22.dp))
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(22.dp))
            .clickable(onClick = onExpandFullScreen)
            .testTag("qr_tab_code")
    ) {
        QrCodeView(
            content = url,
            margin = 2,
            modifier = Modifier.fillMaxSize()
        )
    }
}

@Composable
private fun QrPresetAndUrlSection(
    activeUrl: String,
    releasesUrl: String,
    repoUrl: String,
    onSelectUrl: (String) -> Unit,
    onEditCustomUrl: () -> Unit,
    onCopy: () -> Unit,
    onOpen: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = activeUrl == releasesUrl,
                onClick = { onSelectUrl(releasesUrl) },
                label = { Text("Debug APK Releases") },
                modifier = Modifier.testTag("qr_chip_releases")
            )
            FilterChip(
                selected = activeUrl == repoUrl,
                onClick = { onSelectUrl(repoUrl) },
                label = { Text("GitHub Repo") },
                modifier = Modifier.testTag("qr_chip_repo")
            )
        }

        Surface(
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 12.dp, top = 4.dp, bottom = 4.dp, end = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = activeUrl,
                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFontFamily),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                IconButton(
                    onClick = onEditCustomUrl,
                    modifier = Modifier.testTag("qr_edit_url_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Edit QR URL"
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = onCopy,
                modifier = Modifier
                    .weight(1f)
                    .testTag("qr_copy_button")
            ) {
                Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Copy Link")
            }
            Button(
                onClick = onOpen,
                modifier = Modifier
                    .weight(1f)
                    .testTag("qr_open_button")
            ) {
                Icon(Icons.Default.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Open Link")
            }
        }
    }
}
