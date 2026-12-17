package com.example

import com.example.ui.components.QrCodeEncoder
import com.google.zxing.BinaryBitmap
import com.google.zxing.RGBLuminanceSource
import com.google.zxing.common.HybridBinarizer
import com.google.zxing.qrcode.QRCodeReader
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class QrCodeVerificationTest {

    @Test
    fun githubApkQrCodeEncodesAndDecodesExactUrl() {
        val expectedUrl = "https://github.com/rudysoobran/CutCraft-Studio"
        assertEquals(expectedUrl, QrCodeEncoder.DEFAULT_APK_REPO_URL)

        val matrix = QrCodeEncoder.encodeMatrix(expectedUrl, size = 256)
        assertTrue(matrix.width >= 21 && matrix.height >= 21)

        val w = matrix.width
        val h = matrix.height
        val pixels = IntArray(w * h) { idx ->
            val x = idx % w
            val y = idx / w
            if (matrix.get(x, y)) 0xFF000000.toInt() else 0xFFFFFFFF.toInt()
        }

        val source = RGBLuminanceSource(w, h, pixels)
        val bitmap = BinaryBitmap(HybridBinarizer(source))
        val decoded = QRCodeReader().decode(bitmap)

        assertEquals(expectedUrl, decoded.text)
    }

    @Test
    fun githubReleasesApkQrCodeEncodesAndDecodesExactUrl() {
        val expectedUrl = "https://github.com/rudysoobran/CutCraft-Studio/releases"
        assertEquals(expectedUrl, QrCodeEncoder.DEFAULT_APK_RELEASES_URL)

        val matrix = QrCodeEncoder.encodeMatrix(expectedUrl, size = 256)
        assertTrue(matrix.width >= 21 && matrix.height >= 21)

        val w = matrix.width
        val h = matrix.height
        val pixels = IntArray(w * h) { idx ->
            val x = idx % w
            val y = idx / w
            if (matrix.get(x, y)) 0xFF000000.toInt() else 0xFFFFFFFF.toInt()
        }

        val source = RGBLuminanceSource(w, h, pixels)
        val bitmap = BinaryBitmap(HybridBinarizer(source))
        val decoded = QRCodeReader().decode(bitmap)

        assertEquals(expectedUrl, decoded.text)
    }
}
