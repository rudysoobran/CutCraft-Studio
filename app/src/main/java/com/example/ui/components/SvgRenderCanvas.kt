package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import com.example.data.model.CutOperation
import com.example.data.model.ParsedSvg
import com.example.data.model.StudioItem
import com.example.svg.SvgParser
import com.example.ui.theme.CutPathCoral
import com.example.ui.theme.DrawPathIndigo
import com.example.ui.theme.ScorePathBrass
import kotlin.math.min

/**
 * Renders an SVG string cleanly centered inside any Compose container.
 */
@Composable
fun SvgPreviewCanvas(
    svgContent: String,
    modifier: Modifier = Modifier,
    paddingFraction: Float = 0.1f,
    tintColor: Color? = null
) {
    val parsed = remember(svgContent) {
        SvgParser.parse(svgContent).getOrNull()
    }

    Canvas(modifier = modifier) {
        if (parsed == null) return@Canvas
        drawParsedSvgInBounds(
            parsed = parsed,
            width = size.width,
            height = size.height,
            paddingFraction = paddingFraction,
            tintOverride = tintColor
        )
    }
}

fun DrawScope.drawParsedSvgInBounds(
    parsed: ParsedSvg,
    width: Float,
    height: Float,
    paddingFraction: Float = 0.08f,
    tintOverride: Color? = null,
    hiddenLayers: Set<Int> = emptySet(),
    operation: CutOperation = CutOperation.CUT
) {
    val padX = width * paddingFraction
    val padY = height * paddingFraction
    val availW = (width - padX * 2f).coerceAtLeast(1f)
    val availH = (height - padY * 2f).coerceAtLeast(1f)
    val scale = min(availW / parsed.viewBoxWidth, availH / parsed.viewBoxHeight)
    val drawnW = parsed.viewBoxWidth * scale
    val drawnH = parsed.viewBoxHeight * scale
    val offsetX = (width - drawnW) / 2f - parsed.viewBoxMinX * scale
    val offsetY = (height - drawnH) / 2f - parsed.viewBoxMinY * scale

    withTransform({
        translate(left = offsetX, top = offsetY)
        scale(scaleX = scale, scaleY = scale, pivot = androidx.compose.ui.geometry.Offset.Zero)
    }) {
        parsed.layers.forEach { layer ->
            if (layer.index in hiddenLayers) return@forEach
            val baseFill = tintOverride ?: layer.fillColor
            when (operation) {
                CutOperation.CUT -> {
                    if (baseFill != Color.Transparent) {
                        drawPath(path = layer.composePath, color = baseFill)
                    }
                    val stroke = layer.strokeColor ?: if (baseFill == Color.Transparent) CutPathCoral else null
                    if (stroke != null) {
                        drawPath(
                            path = layer.composePath,
                            color = stroke,
                            style = Stroke(
                                width = (layer.strokeWidth).coerceAtLeast(1.2f),
                                cap = StrokeCap.Round,
                                join = StrokeJoin.Round
                            )
                        )
                    }
                }
                CutOperation.SCORE -> {
                    drawPath(
                        path = layer.composePath,
                        color = ScorePathBrass,
                        style = Stroke(
                            width = 2.2f,
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(5f, 4f)),
                            cap = StrokeCap.Round
                        )
                    )
                }
                CutOperation.DRAW -> {
                    drawPath(
                        path = layer.composePath,
                        color = tintOverride ?: DrawPathIndigo,
                        style = Stroke(
                            width = 2.4f,
                            cap = StrokeCap.Round,
                            join = StrokeJoin.Round
                        )
                    )
                }
            }
        }
    }
}

fun DrawScope.drawStudioItemOnMat(
    item: StudioItem,
    pxPerInch: Float,
    matOriginX: Float,
    matOriginY: Float,
    isSelected: Boolean,
    selectionColor: Color
) {
    val left = matOriginX + item.xInches * pxPerInch
    val top = matOriginY + item.yInches * pxPerInch
    val wPx = item.widthInches * pxPerInch
    val hPx = item.heightInches * pxPerInch
    val centerX = left + wPx / 2f
    val centerY = top + hPx / 2f

    withTransform({
        rotate(degrees = item.rotationDegrees, pivot = androidx.compose.ui.geometry.Offset(centerX, centerY))
        translate(left = left, top = top)
        if (item.flipHorizontal || item.flipVertical) {
            scale(
                scaleX = if (item.flipHorizontal) -1f else 1f,
                scaleY = if (item.flipVertical) -1f else 1f,
                pivot = androidx.compose.ui.geometry.Offset(wPx / 2f, hPx / 2f)
            )
        }
    }) {
        val sx = wPx / item.parsedSvg.viewBoxWidth
        val sy = hPx / item.parsedSvg.viewBoxHeight
        withTransform({
            scale(scaleX = sx, scaleY = sy, pivot = androidx.compose.ui.geometry.Offset.Zero)
            translate(left = -item.parsedSvg.viewBoxMinX, top = -item.parsedSvg.viewBoxMinY)
        }) {
            item.parsedSvg.layers.forEach { layer ->
                if (layer.index in item.hiddenLayerIndices) return@forEach
                val fill = item.tintOverride ?: layer.fillColor
                when (item.operation) {
                    CutOperation.CUT -> {
                        if (fill != Color.Transparent) {
                            drawPath(path = layer.composePath, color = fill)
                        }
                        val stroke = layer.strokeColor
                        if (stroke != null) {
                            drawPath(
                                path = layer.composePath,
                                color = stroke,
                                style = Stroke(
                                    width = layer.strokeWidth.coerceAtLeast(1.2f),
                                    cap = StrokeCap.Round,
                                    join = StrokeJoin.Round
                                )
                            )
                        }
                    }
                    CutOperation.SCORE -> {
                        drawPath(
                            path = layer.composePath,
                            color = ScorePathBrass,
                            style = Stroke(
                                width = 2.4f,
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(5f, 4f)),
                                cap = StrokeCap.Round
                            )
                        )
                    }
                    CutOperation.DRAW -> {
                        drawPath(
                            path = layer.composePath,
                            color = item.tintOverride ?: DrawPathIndigo,
                            style = Stroke(width = 2.4f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                        )
                    }
                }
            }
        }

        if (isSelected) {
            drawRect(
                color = selectionColor,
                topLeft = androidx.compose.ui.geometry.Offset(-4f, -4f),
                size = androidx.compose.ui.geometry.Size(wPx + 8f, hPx + 8f),
                style = Stroke(
                    width = 3f,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f))
                )
            )
            // Corner handles
            val r = 7f
            drawCircle(selectionColor, r, androidx.compose.ui.geometry.Offset(-4f, -4f))
            drawCircle(selectionColor, r, androidx.compose.ui.geometry.Offset(wPx + 4f, -4f))
            drawCircle(selectionColor, r, androidx.compose.ui.geometry.Offset(-4f, hPx + 4f))
            drawCircle(selectionColor, r, androidx.compose.ui.geometry.Offset(wPx + 4f, hPx + 4f))
        }
    }
}
