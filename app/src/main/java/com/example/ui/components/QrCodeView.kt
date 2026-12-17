package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.common.BitMatrix
import com.google.zxing.qrcode.QRCodeWriter
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel

object QrCodeEncoder {
    const val DEFAULT_APK_REPO_URL = "https://github.com/rudysoobran/CutCraft-Studio"
    const val DEFAULT_APK_RELEASES_URL = "$DEFAULT_APK_REPO_URL/releases"

    fun encodeMatrix(content: String, size: Int = 0, margin: Int = 2): BitMatrix {
        val hints = mapOf(
            EncodeHintType.ERROR_CORRECTION to ErrorCorrectionLevel.M,
            EncodeHintType.MARGIN to margin
        )
        return QRCodeWriter().encode(content.trim(), BarcodeFormat.QR_CODE, size, size, hints)
    }
}

@Composable
fun QrCodeView(
    content: String,
    modifier: Modifier = Modifier,
    foregroundColor: Color = Color(0xFF191D1B),
    backgroundColor: Color = Color.White,
    margin: Int = 2
) {
    val matrix = remember(content, margin) {
        runCatching { QrCodeEncoder.encodeMatrix(content, margin = margin) }.getOrNull()
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(backgroundColor)
            .padding(12.dp)
    ) {
        if (matrix != null) {
            Canvas(modifier = Modifier.matchParentSize()) {
                val cols = matrix.width
                val rows = matrix.height
                val cellSize = minOf(size.width / cols, size.height / rows)
                val offsetX = (size.width - cols * cellSize) / 2f
                val offsetY = (size.height - rows * cellSize) / 2f

                for (y in 0 until rows) {
                    for (x in 0 until cols) {
                        if (matrix.get(x, y)) {
                            drawRect(
                                color = foregroundColor,
                                topLeft = Offset(offsetX + x * cellSize, offsetY + y * cellSize),
                                size = Size(cellSize + 0.4f, cellSize + 0.4f)
                            )
                        }
                    }
                }
            }
        }
    }
}
