package com.example

import android.graphics.Bitmap
import android.graphics.Color
import com.example.data.model.MatSize
import com.example.data.model.StudioItem
import com.example.data.repository.MaterialPresets
import com.example.svg.BitmapVectorizer
import com.example.svg.BuiltInSvgLibrary
import com.example.svg.CutCommandGenerator
import com.example.svg.SvgParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class SvgEngineTest {

    @Test
    fun allBuiltInSvgsParseWithLayers() {
        assertEquals(16, BuiltInSvgLibrary.all.size)
        BuiltInSvgLibrary.all.forEach { design ->
            val parsed = SvgParser.parse(design.svgContent)
            assertTrue("Expected ${design.id} to parse cleanly", parsed.isSuccess)
            assertTrue(
                "Expected ${design.id} to have at least 1 layer",
                parsed.getOrThrow().layers.isNotEmpty()
            )
        }
    }

    @Test
    fun cutCommandGeneratorRespectsExploreAir2DialFastModeAndBounds() {
        val design = BuiltInSvgLibrary.all.first()
        val parsed = SvgParser.parse(design.svgContent).getOrThrow()
        val item = StudioItem(
            instanceId = "test1",
            designId = design.id,
            title = design.title,
            svgContent = design.svgContent,
            parsedSvg = parsed,
            xInches = 0f,
            yInches = 0f,
            widthInches = 4f,
            heightInches = 4f
        )
        val vinylPreset = MaterialPresets.findByName("Premium Vinyl")
        val job = CutCommandGenerator.compile(
            items = listOf(item),
            material = vinylPreset,
            mirrorAllForHtv = false,
            copies = 2,
            matSize = MatSize.MAT_12X24,
            fastMode = true
        )

        assertTrue(job.commands.contains("DIAL:VINYL;"))
        assertTrue(job.commands.contains("FM1;"))
        assertTrue(job.totalCutInches > 0f)
        assertTrue(job.fastModeEnabled)
        assertEquals(MatSize.MAT_12X24, job.matSize)
        job.segments.forEach { seg ->
            assertTrue(seg.end.x in 0.25f..11.75f)
            assertTrue(seg.end.y in 0.25f..23.75f)
        }
    }

    @Test
    fun bitmapVectorizerProducesValidSvg() {
        val bmp = Bitmap.createBitmap(48, 48, Bitmap.Config.ARGB_8888)
        bmp.eraseColor(Color.WHITE)
        for (y in 12..36) {
            for (x in 12..36) {
                bmp.setPixel(x, y, Color.BLACK)
            }
        }
        val traced = BitmapVectorizer.traceToSvg(bmp, threshold = 128, invert = false)
        assertTrue(traced.pathCount >= 1)
        val parsed = SvgParser.parse(traced.svgContent)
        assertTrue(parsed.isSuccess)
    }
}
