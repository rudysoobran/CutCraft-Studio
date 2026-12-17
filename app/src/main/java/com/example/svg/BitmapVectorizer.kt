package com.example.svg

import android.graphics.Bitmap
import android.graphics.Color as AndroidColor
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

/**
 * On-device raster-to-SVG contour tracer using luminance thresholding,
 * boundary edge detection, and Ramer-Douglas-Peucker path simplification.
 */
object BitmapVectorizer {

    data class TraceResult(
        val svgContent: String,
        val pathCount: Int,
        val width: Int,
        val height: Int
    )

    fun traceToSvg(
        bitmap: Bitmap,
        threshold: Int = 128,
        invert: Boolean = false
    ): TraceResult {
        val maxDim = 96
        val scale = maxDim.toFloat() / max(bitmap.width, bitmap.height).coerceAtLeast(1)
        val targetW = (bitmap.width * scale).toInt().coerceIn(24, maxDim)
        val targetH = (bitmap.height * scale).toInt().coerceIn(24, maxDim)
        val scaled = Bitmap.createScaledBitmap(bitmap, targetW, targetH, true)

        val mask = Array(targetH) { BooleanArray(targetW) }
        for (y in 0 until targetH) {
            for (x in 0 until targetW) {
                val pixel = scaled.getPixel(x, y)
                val alpha = AndroidColor.alpha(pixel)
                if (alpha < 64) {
                    mask[y][x] = invert
                } else {
                    val r = AndroidColor.red(pixel)
                    val g = AndroidColor.green(pixel)
                    val b = AndroidColor.blue(pixel)
                    val lum = (0.299 * r + 0.587 * g + 0.114 * b).toInt()
                    val isDark = lum < threshold
                    mask[y][x] = if (invert) !isDark else isDark
                }
            }
        }

        // Extract directed boundary edges around foreground pixels using Marching Squares-like edge chaining
        data class GridEdge(val x1: Int, val y1: Int, val x2: Int, val y2: Int)

        val edges = mutableListOf<GridEdge>()
        for (y in 0 until targetH) {
            for (x in 0 until targetW) {
                if (!mask[y][x]) continue
                if (y == 0 || !mask[y - 1][x]) edges.add(GridEdge(x, y, x + 1, y))
                if (x == targetW - 1 || !mask[y][x + 1]) edges.add(GridEdge(x + 1, y, x + 1, y + 1))
                if (y == targetH - 1 || !mask[y + 1][x]) edges.add(GridEdge(x + 1, y + 1, x, y + 1))
                if (x == 0 || !mask[y][x - 1]) edges.add(GridEdge(x, y + 1, x, y))
            }
        }

        val adjacency = HashMap<Long, MutableList<Int>>()
        fun pack(x: Int, y: Int): Long = (x.toLong() shl 16) or (y.toLong() and 0xFFFFL)

        edges.forEachIndexed { index, edge ->
            adjacency.getOrPut(pack(edge.x1, edge.y1)) { mutableListOf() }.add(index)
        }

        val used = BooleanArray(edges.size)
        val loops = mutableListOf<List<Pair<Float, Float>>>()

        for (i in edges.indices) {
            if (used[i]) continue
            val loop = mutableListOf<Pair<Float, Float>>()
            var currIdx = i
            while (!used[currIdx]) {
                used[currIdx] = true
                val e = edges[currIdx]
                loop.add(e.x1.toFloat() to e.y1.toFloat())
                val nextCandidates = adjacency[pack(e.x2, e.y2)] ?: break
                val nextIdx = nextCandidates.firstOrNull { !used[it] } ?: break
                currIdx = nextIdx
            }
            if (loop.size >= 4) {
                val simplified = simplifyClosedLoop(loop, epsilon = 0.85f)
                if (simplified.size >= 3) {
                    loops.add(simplified)
                }
            }
        }

        val pathData = StringBuilder()
        loops.take(60).forEach { pts ->
            pathData.append("M${fmt(pts[0].first)},${fmt(pts[0].second)} ")
            for (k in 1 until pts.size) {
                pathData.append("L${fmt(pts[k].first)},${fmt(pts[k].second)} ")
            }
            pathData.append("Z ")
        }

        val finalPath = if (pathData.isEmpty()) {
            "M12,12 H${targetW - 12} V${targetH - 12} H12 Z"
        } else {
            pathData.toString().trim()
        }

        val svg = """
            <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 $targetW $targetH">
              <path id="Traced Contour" fill="#0D7C66" stroke="#191D1B" stroke-width="0.6" d="$finalPath" />
            </svg>
        """.trimIndent()

        return TraceResult(
            svgContent = svg,
            pathCount = loops.size.coerceAtLeast(1),
            width = targetW,
            height = targetH
        )
    }

    private fun simplifyClosedLoop(
        pts: List<Pair<Float, Float>>,
        epsilon: Float
    ): List<Pair<Float, Float>> {
        if (pts.size <= 4) return pts
        return rdp(pts, epsilon)
    }

    private fun rdp(pts: List<Pair<Float, Float>>, epsilon: Float): List<Pair<Float, Float>> {
        if (pts.size < 3) return pts
        var maxDist = 0f
        var index = 0
        val end = pts.lastIndex
        for (i in 1 until end) {
            val d = pointLineDist(pts[i], pts[0], pts[end])
            if (d > maxDist) {
                maxDist = d
                index = i
            }
        }
        return if (maxDist > epsilon) {
            val left = rdp(pts.subList(0, index + 1), epsilon)
            val right = rdp(pts.subList(index, pts.size), epsilon)
            left.dropLast(1) + right
        } else {
            listOf(pts.first(), pts.last())
        }
    }

    private fun pointLineDist(
        p: Pair<Float, Float>,
        a: Pair<Float, Float>,
        b: Pair<Float, Float>
    ): Float {
        val dx = b.first - a.first
        val dy = b.second - a.second
        val lenSq = dx * dx + dy * dy
        if (lenSq < 1e-6f) {
            return min(abs(p.first - a.first) + abs(p.second - a.second), 999f)
        }
        val num = abs(dy * p.first - dx * p.second + b.first * a.second - b.second * a.first)
        return num / kotlin.math.sqrt(lenSq)
    }

    private fun fmt(v: Float): String = String.format(java.util.Locale.US, "%.1f", v)
}
