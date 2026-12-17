package com.example.svg

import android.util.Xml
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import com.example.data.model.ParsedSvg
import com.example.data.model.SvgLayer
import com.example.data.model.SvgPoint
import org.xmlpull.v1.XmlPullParser
import java.io.StringReader
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt

object SvgParser {

    private data class Matrix2D(
        val a: Float = 1f,
        val b: Float = 0f,
        val c: Float = 0f,
        val d: Float = 1f,
        val tx: Float = 0f,
        val ty: Float = 0f
    ) {
        fun map(x: Float, y: Float): SvgPoint = SvgPoint(
            x = a * x + c * y + tx,
            y = b * x + d * y + ty
        )

        fun concat(other: Matrix2D): Matrix2D = Matrix2D(
            a = a * other.a + c * other.b,
            b = b * other.a + d * other.b,
            c = a * other.c + c * other.d,
            d = b * other.c + d * other.d,
            tx = a * other.tx + c * other.ty + tx,
            ty = b * other.tx + d * other.ty + ty
        )
    }

    private data class StyleState(
        val fill: Color? = Color(0xFF191D1B),
        val stroke: Color? = null,
        val strokeWidth: Float = 1.5f
    )

    fun parse(svgContent: String): Result<ParsedSvg> = runCatching {
        val trimmed = svgContent.trim()
        require(trimmed.contains("<svg", ignoreCase = true)) {
            "File does not contain a valid <svg> root element."
        }

        val parser = Xml.newPullParser()
        parser.setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, false)
        parser.setInput(StringReader(trimmed))

        var viewBoxMinX = 0f
        var viewBoxMinY = 0f
        var viewBoxWidth = 100f
        var viewBoxHeight = 100f
        var hasViewBox = false

        val layers = mutableListOf<SvgLayer>()
        val matrixStack = ArrayDeque<Matrix2D>().apply { addLast(Matrix2D()) }
        val styleStack = ArrayDeque<StyleState>().apply { addLast(StyleState()) }

        var eventType = parser.eventType
        while (eventType != XmlPullParser.END_DOCUMENT) {
            when (eventType) {
                XmlPullParser.START_TAG -> {
                    val tag = parser.name.lowercase()
                    val parentMatrix = matrixStack.last()
                    val parentStyle = styleStack.last()

                    val localMatrix = parseTransform(parser.getAttributeValue(null, "transform"))
                    val currentMatrix = parentMatrix.concat(localMatrix)
                    val currentStyle = parseStyle(parser, parentStyle)

                    matrixStack.addLast(currentMatrix)
                    styleStack.addLast(currentStyle)

                    when (tag) {
                        "svg" -> {
                            val vb = parser.getAttributeValue(null, "viewBox")
                            if (!vb.isNullOrBlank()) {
                                val nums = extractNumbers(vb)
                                if (nums.size >= 4 && nums[2] > 0f && nums[3] > 0f) {
                                    viewBoxMinX = nums[0]
                                    viewBoxMinY = nums[1]
                                    viewBoxWidth = nums[2]
                                    viewBoxHeight = nums[3]
                                    hasViewBox = true
                                }
                            }
                            if (!hasViewBox) {
                                val w = parseDimension(parser.getAttributeValue(null, "width"))
                                val h = parseDimension(parser.getAttributeValue(null, "height"))
                                if (w != null && w > 0f) viewBoxWidth = w
                                if (h != null && h > 0f) viewBoxHeight = h
                            }
                        }
                        "path" -> {
                            val d = parser.getAttributeValue(null, "d")
                            val id = parser.getAttributeValue(null, "id") ?: "Path ${layers.size + 1}"
                            if (!d.isNullOrBlank()) {
                                val polylines = parsePathToPolylines(d, currentMatrix)
                                if (polylines.isNotEmpty()) {
                                    layers.add(buildLayer(layers.size, id, polylines, currentStyle))
                                }
                            }
                        }
                        "rect" -> {
                            val x = parseDimension(parser.getAttributeValue(null, "x")) ?: 0f
                            val y = parseDimension(parser.getAttributeValue(null, "y")) ?: 0f
                            val w = parseDimension(parser.getAttributeValue(null, "width")) ?: 0f
                            val h = parseDimension(parser.getAttributeValue(null, "height")) ?: 0f
                            if (w > 0f && h > 0f) {
                                val rx = min(parseDimension(parser.getAttributeValue(null, "rx")) ?: 0f, w / 2f)
                                val ry = min(parseDimension(parser.getAttributeValue(null, "ry")) ?: rx, h / 2f)
                                val d = if (rx > 0f || ry > 0f) {
                                    val rX = if (rx > 0f) rx else ry
                                    val rY = if (ry > 0f) ry else rx
                                    "M${x + rX},$y H${x + w - rX} A$rX,$rY 0 0 1 ${x + w},${y + rY} " +
                                        "V${y + h - rY} A$rX,$rY 0 0 1 ${x + w - rX},${y + h} " +
                                        "H${x + rX} A$rX,$rY 0 0 1 $x,${y + h - rY} " +
                                        "V${y + rY} A$rX,$rY 0 0 1 ${x + rX},$y Z"
                                } else {
                                    "M$x,$y H${x + w} V${y + h} H$x Z"
                                }
                                val id = parser.getAttributeValue(null, "id") ?: "Rectangle ${layers.size + 1}"
                                val polylines = parsePathToPolylines(d, currentMatrix)
                                if (polylines.isNotEmpty()) {
                                    layers.add(buildLayer(layers.size, id, polylines, currentStyle))
                                }
                            }
                        }
                        "circle" -> {
                            val cx = parseDimension(parser.getAttributeValue(null, "cx")) ?: 0f
                            val cy = parseDimension(parser.getAttributeValue(null, "cy")) ?: 0f
                            val r = parseDimension(parser.getAttributeValue(null, "r")) ?: 0f
                            if (r > 0f) {
                                val pts = sampleEllipse(cx, cy, r, r, currentMatrix)
                                val id = parser.getAttributeValue(null, "id") ?: "Circle ${layers.size + 1}"
                                layers.add(buildLayer(layers.size, id, listOf(pts), currentStyle))
                            }
                        }
                        "ellipse" -> {
                            val cx = parseDimension(parser.getAttributeValue(null, "cx")) ?: 0f
                            val cy = parseDimension(parser.getAttributeValue(null, "cy")) ?: 0f
                            val rx = parseDimension(parser.getAttributeValue(null, "rx")) ?: 0f
                            val ry = parseDimension(parser.getAttributeValue(null, "ry")) ?: 0f
                            if (rx > 0f && ry > 0f) {
                                val pts = sampleEllipse(cx, cy, rx, ry, currentMatrix)
                                val id = parser.getAttributeValue(null, "id") ?: "Ellipse ${layers.size + 1}"
                                layers.add(buildLayer(layers.size, id, listOf(pts), currentStyle))
                            }
                        }
                        "polygon", "polyline" -> {
                            val ptsAttr = parser.getAttributeValue(null, "points")
                            if (!ptsAttr.isNullOrBlank()) {
                                val nums = extractNumbers(ptsAttr)
                                val pts = mutableListOf<SvgPoint>()
                                var i = 0
                                while (i + 1 < nums.size) {
                                    pts.add(currentMatrix.map(nums[i], nums[i + 1]))
                                    i += 2
                                }
                                if (tag == "polygon" && pts.isNotEmpty()) {
                                    pts.add(pts.first())
                                }
                                if (pts.size >= 2) {
                                    val id = parser.getAttributeValue(null, "id") ?: "${tag.replaceFirstChar { it.uppercase() }} ${layers.size + 1}"
                                    layers.add(buildLayer(layers.size, id, listOf(pts), currentStyle))
                                }
                            }
                        }
                        "line" -> {
                            val x1 = parseDimension(parser.getAttributeValue(null, "x1")) ?: 0f
                            val y1 = parseDimension(parser.getAttributeValue(null, "y1")) ?: 0f
                            val x2 = parseDimension(parser.getAttributeValue(null, "x2")) ?: 0f
                            val y2 = parseDimension(parser.getAttributeValue(null, "y2")) ?: 0f
                            val pts = listOf(currentMatrix.map(x1, y1), currentMatrix.map(x2, y2))
                            val id = parser.getAttributeValue(null, "id") ?: "Line ${layers.size + 1}"
                            layers.add(buildLayer(layers.size, id, listOf(pts), currentStyle))
                        }
                    }
                }
                XmlPullParser.END_TAG -> {
                    if (matrixStack.size > 1) matrixStack.removeLast()
                    if (styleStack.size > 1) styleStack.removeLast()
                }
            }
            eventType = parser.next()
        }

        require(layers.isNotEmpty()) {
            "No cuttable vector paths (<path>, <rect>, <circle>, <polygon>) found in SVG."
        }

        if (!hasViewBox) {
            var minX = Float.POSITIVE_INFINITY
            var minY = Float.POSITIVE_INFINITY
            var maxX = Float.NEGATIVE_INFINITY
            var maxY = Float.NEGATIVE_INFINITY
            layers.forEach { layer ->
                layer.polylines.forEach { poly ->
                    poly.forEach { p ->
                        minX = min(minX, p.x)
                        minY = min(minY, p.y)
                        maxX = max(maxX, p.x)
                        maxY = max(maxY, p.y)
                    }
                }
            }
            if (minX.isFinite() && maxX > minX && maxY > minY) {
                viewBoxMinX = minX
                viewBoxMinY = minY
                viewBoxWidth = maxX - minX
                viewBoxHeight = maxY - minY
            }
        }

        ParsedSvg(
            viewBoxMinX = viewBoxMinX,
            viewBoxMinY = viewBoxMinY,
            viewBoxWidth = max(viewBoxWidth, 1f),
            viewBoxHeight = max(viewBoxHeight, 1f),
            layers = layers
        )
    }

    private fun buildLayer(
        index: Int,
        name: String,
        polylines: List<List<SvgPoint>>,
        style: StyleState
    ): SvgLayer {
        val path = Path()
        polylines.forEach { poly ->
            if (poly.isNotEmpty()) {
                path.moveTo(poly[0].x, poly[0].y)
                for (i in 1 until poly.size) {
                    path.lineTo(poly[i].x, poly[i].y)
                }
            }
        }
        return SvgLayer(
            index = index,
            name = name,
            composePath = path,
            polylines = polylines,
            fillColor = style.fill ?: Color.Transparent,
            strokeColor = style.stroke,
            strokeWidth = style.strokeWidth
        )
    }

    private fun sampleEllipse(
        cx: Float,
        cy: Float,
        rx: Float,
        ry: Float,
        matrix: Matrix2D
    ): List<SvgPoint> {
        val segments = 48
        val pts = ArrayList<SvgPoint>(segments + 1)
        for (i in 0..segments) {
            val angle = (2.0 * PI * i) / segments
            val px = cx + rx * cos(angle).toFloat()
            val py = cy + ry * sin(angle).toFloat()
            pts.add(matrix.map(px, py))
        }
        return pts
    }

    private fun parseStyle(parser: XmlPullParser, parent: StyleState): StyleState {
        var fill = parent.fill
        var stroke = parent.stroke
        var strokeWidth = parent.strokeWidth

        val fillAttr = parser.getAttributeValue(null, "fill")
        if (fillAttr != null) fill = parseColor(fillAttr)

        val strokeAttr = parser.getAttributeValue(null, "stroke")
        if (strokeAttr != null) stroke = parseColor(strokeAttr)

        val swAttr = parser.getAttributeValue(null, "stroke-width")
        if (swAttr != null) {
            parseDimension(swAttr)?.let { strokeWidth = it }
        }

        val inlineStyle = parser.getAttributeValue(null, "style")
        if (!inlineStyle.isNullOrBlank()) {
            inlineStyle.split(";").forEach { prop ->
                val parts = prop.split(":", limit = 2)
                if (parts.size == 2) {
                    val key = parts[0].trim().lowercase()
                    val value = parts[1].trim()
                    when (key) {
                        "fill" -> fill = parseColor(value)
                        "stroke" -> stroke = parseColor(value)
                        "stroke-width" -> parseDimension(value)?.let { strokeWidth = it }
                    }
                }
            }
        }
        return StyleState(fill = fill, stroke = stroke, strokeWidth = strokeWidth)
    }

    private fun parseColor(raw: String): Color? {
        val value = raw.trim().lowercase()
        if (value == "none" || value == "transparent") return null
        if (value.startsWith("#")) {
            val hex = value.drop(1)
            return when (hex.length) {
                3 -> {
                    val r = hex[0].toString().repeat(2).toIntOrNull(16) ?: return null
                    val g = hex[1].toString().repeat(2).toIntOrNull(16) ?: return null
                    val b = hex[2].toString().repeat(2).toIntOrNull(16) ?: return null
                    Color(r, g, b)
                }
                6 -> {
                    val rgb = hex.toLongOrNull(16) ?: return null
                    Color((0xFF000000L or rgb).toInt())
                }
                8 -> {
                    val argb = hex.toLongOrNull(16) ?: return null
                    Color(argb.toInt())
                }
                else -> null
            }
        }
        return when (value) {
            "black" -> Color.Black
            "white" -> Color.White
            "red" -> Color(0xFFD93829)
            "green", "teal" -> Color(0xFF0D7C66)
            "blue", "navy" -> Color(0xFF28559A)
            "coral", "orange" -> Color(0xFFD95D39)
            "gold", "yellow" -> Color(0xFFD49A2A)
            "gray", "grey" -> Color(0xFF6B7280)
            "pink" -> Color(0xFFD96B98)
            "purple" -> Color(0xFF7B4B94)
            else -> Color(0xFF191D1B)
        }
    }

    private fun parseTransform(raw: String?): Matrix2D {
        if (raw.isNullOrBlank()) return Matrix2D()
        var result = Matrix2D()
        val regex = Regex("""(translate|scale|rotate)\s*\(([^)]*)\)""")
        regex.findAll(raw).forEach { match ->
            val fn = match.groupValues[1].lowercase()
            val args = extractNumbers(match.groupValues[2])
            val m = when (fn) {
                "translate" -> {
                    val tx = args.getOrElse(0) { 0f }
                    val ty = args.getOrElse(1) { 0f }
                    Matrix2D(tx = tx, ty = ty)
                }
                "scale" -> {
                    val sx = args.getOrElse(0) { 1f }
                    val sy = args.getOrElse(1) { sx }
                    Matrix2D(a = sx, d = sy)
                }
                "rotate" -> {
                    val deg = args.getOrElse(0) { 0f }
                    val cx = args.getOrElse(1) { 0f }
                    val cy = args.getOrElse(2) { 0f }
                    val rad = deg * (PI / 180.0)
                    val cosA = cos(rad).toFloat()
                    val sinA = sin(rad).toFloat()
                    Matrix2D(tx = cx, ty = cy)
                        .concat(Matrix2D(a = cosA, b = sinA, c = -sinA, d = cosA))
                        .concat(Matrix2D(tx = -cx, ty = -cy))
                }
                else -> Matrix2D()
            }
            result = result.concat(m)
        }
        return result
    }

    private fun parseDimension(raw: String?): Float? {
        if (raw.isNullOrBlank()) return null
        val cleaned = raw.trim()
            .removeSuffix("px")
            .removeSuffix("pt")
            .removeSuffix("mm")
            .removeSuffix("cm")
            .removeSuffix("in")
        return cleaned.toFloatOrNull()
    }

    private fun extractNumbers(raw: String): List<Float> {
        val regex = Regex("""[-+]?(?:\d+\.?\d*|\.\d+)(?:[eE][-+]?\d+)?""")
        return regex.findAll(raw).mapNotNull { it.value.toFloatOrNull() }.toList()
    }

    private sealed class PathToken {
        data class Cmd(val ch: Char) : PathToken()
        data class Num(val v: Float) : PathToken()
    }

    private fun tokenizePath(d: String): List<PathToken> {
        val tokens = mutableListOf<PathToken>()
        var i = 0
        val n = d.length
        while (i < n) {
            val ch = d[i]
            if (ch.isWhitespace() || ch == ',') {
                i++
                continue
            }
            if (ch.isLetter() && ch != 'e' && ch != 'E') {
                tokens.add(PathToken.Cmd(ch))
                i++
                continue
            }
            val start = i
            if (ch == '+' || ch == '-') i++
            var hasDot = false
            var hasExp = false
            while (i < n) {
                val c = d[i]
                when {
                    c.isDigit() -> i++
                    c == '.' && !hasDot && !hasExp -> {
                        hasDot = true
                        i++
                    }
                    (c == 'e' || c == 'E') && !hasExp -> {
                        hasExp = true
                        i++
                        if (i < n && (d[i] == '+' || d[i] == '-')) i++
                    }
                    else -> break
                }
            }
            d.substring(start, i).toFloatOrNull()?.let {
                tokens.add(PathToken.Num(it))
            }
            if (i == start) i++
        }
        return tokens
    }

    private fun parsePathToPolylines(d: String, matrix: Matrix2D): List<List<SvgPoint>> {
        val tokens = tokenizePath(d)
        val polylines = mutableListOf<MutableList<SvgPoint>>()
        var currentPoly = mutableListOf<SvgPoint>()

        var curX = 0f
        var curY = 0f
        var startX = 0f
        var startY = 0f
        var lastCubicCtrlX = 0f
        var lastCubicCtrlY = 0f
        var lastQuadCtrlX = 0f
        var lastQuadCtrlY = 0f
        var prevCmd = ' '
        var cmd = ' '
        var idx = 0

        fun hasNextNum(): Boolean = idx < tokens.size && tokens[idx] is PathToken.Num
        fun nextNum(): Float = (tokens[idx++] as PathToken.Num).v

        fun appendPoint(x: Float, y: Float) {
            currentPoly.add(matrix.map(x, y))
        }

        while (idx < tokens.size) {
            val t = tokens[idx]
            if (t is PathToken.Cmd) {
                cmd = t.ch
                idx++
                if (cmd == 'Z' || cmd == 'z') {
                    if (currentPoly.isNotEmpty()) {
                        appendPoint(startX, startY)
                        polylines.add(currentPoly)
                        currentPoly = mutableListOf()
                    }
                    curX = startX
                    curY = startY
                    prevCmd = cmd
                    continue
                }
                if (!hasNextNum()) {
                    prevCmd = cmd
                    continue
                }
            } else {
                if (cmd == 'M') cmd = 'L'
                else if (cmd == 'm') cmd = 'l'
            }

            when (cmd) {
                'M', 'm' -> {
                    val nx = nextNum() + if (cmd == 'm') curX else 0f
                    val ny = nextNum() + if (cmd == 'm') curY else 0f
                    if (currentPoly.size >= 2) {
                        polylines.add(currentPoly)
                    }
                    currentPoly = mutableListOf()
                    curX = nx
                    curY = ny
                    startX = nx
                    startY = ny
                    appendPoint(curX, curY)
                    prevCmd = cmd
                    cmd = if (cmd == 'm') 'l' else 'L'
                }
                'L', 'l' -> {
                    val nx = nextNum() + if (cmd == 'l') curX else 0f
                    val ny = nextNum() + if (cmd == 'l') curY else 0f
                    curX = nx
                    curY = ny
                    appendPoint(curX, curY)
                    prevCmd = cmd
                }
                'H', 'h' -> {
                    val nx = nextNum() + if (cmd == 'h') curX else 0f
                    curX = nx
                    appendPoint(curX, curY)
                    prevCmd = cmd
                }
                'V', 'v' -> {
                    val ny = nextNum() + if (cmd == 'v') curY else 0f
                    curY = ny
                    appendPoint(curX, curY)
                    prevCmd = cmd
                }
                'C', 'c' -> {
                    val rel = cmd == 'c'
                    val x1 = nextNum() + if (rel) curX else 0f
                    val y1 = nextNum() + if (rel) curY else 0f
                    val x2 = nextNum() + if (rel) curX else 0f
                    val y2 = nextNum() + if (rel) curY else 0f
                    val x3 = nextNum() + if (rel) curX else 0f
                    val y3 = nextNum() + if (rel) curY else 0f
                    sampleCubic(curX, curY, x1, y1, x2, y2, x3, y3).forEach { (px, py) ->
                        appendPoint(px, py)
                    }
                    lastCubicCtrlX = x2
                    lastCubicCtrlY = y2
                    curX = x3
                    curY = y3
                    prevCmd = cmd
                }
                'S', 's' -> {
                    val rel = cmd == 's'
                    val x1 = if (prevCmd in listOf('C', 'c', 'S', 's')) 2 * curX - lastCubicCtrlX else curX
                    val y1 = if (prevCmd in listOf('C', 'c', 'S', 's')) 2 * curY - lastCubicCtrlY else curY
                    val x2 = nextNum() + if (rel) curX else 0f
                    val y2 = nextNum() + if (rel) curY else 0f
                    val x3 = nextNum() + if (rel) curX else 0f
                    val y3 = nextNum() + if (rel) curY else 0f
                    sampleCubic(curX, curY, x1, y1, x2, y2, x3, y3).forEach { (px, py) ->
                        appendPoint(px, py)
                    }
                    lastCubicCtrlX = x2
                    lastCubicCtrlY = y2
                    curX = x3
                    curY = y3
                    prevCmd = cmd
                }
                'Q', 'q' -> {
                    val rel = cmd == 'q'
                    val x1 = nextNum() + if (rel) curX else 0f
                    val y1 = nextNum() + if (rel) curY else 0f
                    val x2 = nextNum() + if (rel) curX else 0f
                    val y2 = nextNum() + if (rel) curY else 0f
                    sampleQuad(curX, curY, x1, y1, x2, y2).forEach { (px, py) ->
                        appendPoint(px, py)
                    }
                    lastQuadCtrlX = x1
                    lastQuadCtrlY = y1
                    curX = x2
                    curY = y2
                    prevCmd = cmd
                }
                'T', 't' -> {
                    val rel = cmd == 't'
                    val x1 = if (prevCmd in listOf('Q', 'q', 'T', 't')) 2 * curX - lastQuadCtrlX else curX
                    val y1 = if (prevCmd in listOf('Q', 'q', 'T', 't')) 2 * curY - lastQuadCtrlY else curY
                    val x2 = nextNum() + if (rel) curX else 0f
                    val y2 = nextNum() + if (rel) curY else 0f
                    sampleQuad(curX, curY, x1, y1, x2, y2).forEach { (px, py) ->
                        appendPoint(px, py)
                    }
                    lastQuadCtrlX = x1
                    lastQuadCtrlY = y1
                    curX = x2
                    curY = y2
                    prevCmd = cmd
                }
                'A', 'a' -> {
                    val rel = cmd == 'a'
                    val rx = nextNum()
                    val ry = nextNum()
                    val xAxisRot = nextNum()
                    val largeArc = nextNum() != 0f
                    val sweep = nextNum() != 0f
                    val x = nextNum() + if (rel) curX else 0f
                    val y = nextNum() + if (rel) curY else 0f
                    sampleArc(curX, curY, rx, ry, xAxisRot, largeArc, sweep, x, y).forEach { (px, py) ->
                        appendPoint(px, py)
                    }
                    curX = x
                    curY = y
                    prevCmd = cmd
                }
                else -> idx++
            }
        }
        if (currentPoly.size >= 2) {
            polylines.add(currentPoly)
        }
        return polylines
    }

    private fun sampleCubic(
        x0: Float, y0: Float,
        x1: Float, y1: Float,
        x2: Float, y2: Float,
        x3: Float, y3: Float
    ): List<Pair<Float, Float>> {
        val steps = 12
        val out = ArrayList<Pair<Float, Float>>(steps)
        for (i in 1..steps) {
            val t = i / steps.toFloat()
            val u = 1f - t
            val tt = t * t
            val uu = u * u
            val uuu = uu * u
            val ttt = tt * t
            val px = uuu * x0 + 3f * uu * t * x1 + 3f * u * tt * x2 + ttt * x3
            val py = uuu * y0 + 3f * uu * t * y1 + 3f * u * tt * y2 + ttt * y3
            out.add(px to py)
        }
        return out
    }

    private fun sampleQuad(
        x0: Float, y0: Float,
        x1: Float, y1: Float,
        x2: Float, y2: Float
    ): List<Pair<Float, Float>> {
        val steps = 10
        val out = ArrayList<Pair<Float, Float>>(steps)
        for (i in 1..steps) {
            val t = i / steps.toFloat()
            val u = 1f - t
            val px = u * u * x0 + 2f * u * t * x1 + t * t * x2
            val py = u * u * y0 + 2f * u * t * y1 + t * t * y2
            out.add(px to py)
        }
        return out
    }

    private fun sampleArc(
        x0: Float, y0: Float,
        rxIn: Float, ryIn: Float,
        angleDeg: Float,
        largeArcFlag: Boolean,
        sweepFlag: Boolean,
        x: Float, y: Float
    ): List<Pair<Float, Float>> {
        if (x0 == x && y0 == y) return emptyList()
        var rx = abs(rxIn)
        var ry = abs(ryIn)
        if (rx < 1e-4f || ry < 1e-4f) return listOf(x to y)

        val phi = angleDeg * (PI / 180.0)
        val cosPhi = cos(phi)
        val sinPhi = sin(phi)

        val dx2 = (x0 - x) / 2.0
        val dy2 = (y0 - y) / 2.0
        val x1p = cosPhi * dx2 + sinPhi * dy2
        val y1p = -sinPhi * dx2 + cosPhi * dy2

        val rxSq = rx * rx.toDouble()
        val rySq = ry * ry.toDouble()
        val x1pSq = x1p * x1p
        val y1pSq = y1p * y1p

        val lambda = x1pSq / rxSq + y1pSq / rySq
        if (lambda > 1.0) {
            val s = sqrt(lambda)
            rx = (rx * s).toFloat()
            ry = (ry * s).toFloat()
        }

        val rxD = rx.toDouble()
        val ryD = ry.toDouble()
        val num = max(0.0, rxD * rxD * ryD * ryD - rxD * rxD * y1pSq - ryD * ryD * x1pSq)
        val den = rxD * rxD * y1pSq + ryD * ryD * x1pSq
        val coef = (if (largeArcFlag == sweepFlag) -1.0 else 1.0) *
            if (den > 1e-9) sqrt(num / den) else 0.0

        val cxp = coef * (rxD * y1p / ryD)
        val cyp = coef * -(ryD * x1p / rxD)

        val cx = cosPhi * cxp - sinPhi * cyp + (x0 + x) / 2.0
        val cy = sinPhi * cxp + cosPhi * cyp + (y0 + y) / 2.0

        fun vecAngle(ux: Double, uy: Double, vx: Double, vy: Double): Double {
            val dot = ux * vx + uy * vy
            val len = sqrt(ux * ux + uy * uy) * sqrt(vx * vx + vy * vy)
            val ratio = if (len > 1e-9) (dot / len).coerceIn(-1.0, 1.0) else 1.0
            val sign = if (ux * vy - uy * vx < 0) -1.0 else 1.0
            return sign * acos(ratio)
        }

        val theta1 = vecAngle(1.0, 0.0, (x1p - cxp) / rxD, (y1p - cyp) / ryD)
        var dTheta = vecAngle(
            (x1p - cxp) / rxD, (y1p - cyp) / ryD,
            (-x1p - cxp) / rxD, (-y1p - cyp) / ryD
        )
        if (!sweepFlag && dTheta > 0) dTheta -= 2.0 * PI
        if (sweepFlag && dTheta < 0) dTheta += 2.0 * PI

        val steps = max(8, ceil(abs(dTheta) / (PI / 12.0)).toInt())
        val out = ArrayList<Pair<Float, Float>>(steps)
        for (i in 1..steps) {
            val t = theta1 + dTheta * (i / steps.toDouble())
            val px = cosPhi * rxD * cos(t) - sinPhi * ryD * sin(t) + cx
            val py = sinPhi * rxD * cos(t) + cosPhi * ryD * sin(t) + cy
            out.add(px.toFloat() to py.toFloat())
        }
        return out
    }
}
