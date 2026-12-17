package com.example.svg

import com.example.data.model.MatSize
import com.example.data.model.MaterialPreset
import com.example.data.model.StudioItem
import com.example.data.model.SvgPoint
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

data class CutSegment(
    val start: SvgPoint,
    val end: SvgPoint,
    val isTravel: Boolean
)

data class CompiledCutJob(
    val segments: List<CutSegment>,
    val commands: List<String>,
    val totalCutInches: Float,
    val estimatedSeconds: Int,
    val matSize: MatSize,
    val fastModeEnabled: Boolean
)

object CutCommandGenerator {

    /**
     * Transforms each visible StudioItem layer into Explore Air 2 mat inch coordinates
     * (11.5" x 11.5" safe cut area on 12x12 mat, or 11.5" x 23.5" on 12x24 mat),
     * applies mirroring if enabled for HTV/Iron-On, repeats for requested copies,
     * and compiles plotter instructions (1 unit = 0.001 inch) with Fast Mode support.
     */
    fun compile(
        items: List<StudioItem>,
        material: MaterialPreset,
        mirrorAllForHtv: Boolean,
        copies: Int,
        matSize: MatSize = MatSize.MAT_12X12,
        fastMode: Boolean = false
    ): CompiledCutJob {
        val segments = mutableListOf<CutSegment>()
        val commands = mutableListOf<String>()
        var totalCutInches = 0f
        var prevEnd = SvgPoint(0f, 0f)

        val effectiveFastMode = fastMode && material.supportsFastMode
        val effectiveSpeed = if (effectiveFastMode) (material.speedLevel + 2).coerceAtMost(7) else material.speedLevel

        // Explore Air 2 job header with dial/custom force, speed, fast mode, and pass count
        commands.add("IN;")
        commands.add("DIAL:${material.dialPosition.name};")
        commands.add("FX${material.pressureGrams};")
        commands.add("VS$effectiveSpeed;")
        commands.add("FM${if (effectiveFastMode) 1 else 0};")
        commands.add("MP${material.multiPass};")

        val maxW = matSize.widthInches
        val maxH = matSize.heightInches
        val copyOffsets = computeCopyOffsets(items, copies, matSize)

        for (copyOffset in copyOffsets) {
            for (item in items) {
                val vbW = item.parsedSvg.viewBoxWidth
                val vbH = item.parsedSvg.viewBoxHeight
                val vbMinX = item.parsedSvg.viewBoxMinX
                val vbMinY = item.parsedSvg.viewBoxMinY
                val centerX = item.xInches + copyOffset.x + item.widthInches / 2f
                val centerY = item.yInches + copyOffset.y + item.heightInches / 2f
                val rad = item.rotationDegrees * (PI / 180.0)
                val cosA = cos(rad).toFloat()
                val sinA = sin(rad).toFloat()

                fun transformPoint(pt: SvgPoint): SvgPoint {
                    var nx = ((pt.x - vbMinX) / vbW) - 0.5f
                    var ny = ((pt.y - vbMinY) / vbH) - 0.5f
                    if (item.flipHorizontal) nx = -nx
                    if (item.flipVertical) ny = -ny
                    val sx = nx * item.widthInches
                    val sy = ny * item.heightInches
                    val rx = sx * cosA - sy * sinA
                    val ry = sx * sinA + sy * cosA
                    var matX = (centerX + rx).coerceIn(0.25f, maxW - 0.25f)
                    val matY = (centerY + ry).coerceIn(0.25f, maxH - 0.25f)
                    if (mirrorAllForHtv) {
                        matX = (maxW - matX).coerceIn(0.25f, maxW - 0.25f)
                    }
                    return SvgPoint(matX, matY)
                }

                item.parsedSvg.layers
                    .filter { it.index !in item.hiddenLayerIndices }
                    .forEach { layer ->
                        repeat(material.multiPass) {
                            layer.polylines.forEach { poly ->
                                if (poly.size >= 2) {
                                    val mapped = poly.map(::transformPoint)
                                    val first = mapped.first()
                                    if (hypot((first.x - prevEnd.x).toDouble(), (first.y - prevEnd.y).toDouble()) > 0.01) {
                                        segments.add(CutSegment(prevEnd, first, isTravel = true))
                                        commands.add("PU${toPlotUnits(first.x)},${toPlotUnits(first.y)};")
                                    }
                                    for (i in 1 until mapped.size) {
                                        val a = mapped[i - 1]
                                        val b = mapped[i]
                                        val dist = hypot((b.x - a.x).toDouble(), (b.y - a.y).toDouble()).toFloat()
                                        if (dist > 0.0005f) {
                                            segments.add(CutSegment(a, b, isTravel = false))
                                            commands.add("PD${toPlotUnits(b.x)},${toPlotUnits(b.y)};")
                                            totalCutInches += dist
                                        }
                                    }
                                    prevEnd = mapped.last()
                                }
                            }
                        }
                    }
            }
        }

        commands.add("PU0,0;")
        commands.add("SP0;")

        val baseInchesPerSecond = when (material.speedLevel) {
            1 -> 1.2f
            2 -> 2.0f
            3 -> 3.0f
            4 -> 4.2f
            else -> 5.5f
        }
        val effectiveRate = if (effectiveFastMode) baseInchesPerSecond * 1.85f else baseInchesPerSecond
        val estimatedSeconds = ((totalCutInches / effectiveRate) + 3f).toInt().coerceAtLeast(3)

        return CompiledCutJob(
            segments = segments,
            commands = commands,
            totalCutInches = totalCutInches,
            estimatedSeconds = estimatedSeconds,
            matSize = matSize,
            fastModeEnabled = effectiveFastMode
        )
    }

    private fun computeCopyOffsets(items: List<StudioItem>, copies: Int, matSize: MatSize): List<SvgPoint> {
        if (copies <= 1 || items.isEmpty()) return listOf(SvgPoint(0f, 0f))
        val minX = items.minOf { it.xInches }
        val minY = items.minOf { it.yInches }
        val maxX = items.maxOf { it.xInches + it.widthInches }
        val maxY = items.maxOf { it.yInches + it.heightInches }
        val groupW = (maxX - minX).coerceAtLeast(1f) + 0.35f
        val groupH = (maxY - minY).coerceAtLeast(1f) + 0.35f

        val offsets = mutableListOf<SvgPoint>()
        var col = 0
        var row = 0
        for (i in 0 until copies) {
            val dx = col * groupW
            if (maxX + dx > matSize.widthInches - 0.25f && col > 0) {
                col = 0
                row++
            }
            val finalDx = col * groupW
            val finalDy = row * groupH
            if (maxY + finalDy <= matSize.heightInches - 0.25f) {
                offsets.add(SvgPoint(finalDx, finalDy))
            }
            col++
        }
        return if (offsets.isEmpty()) listOf(SvgPoint(0f, 0f)) else offsets
    }

    private fun toPlotUnits(inches: Float): Int = (inches * 1000f).toInt()
}
