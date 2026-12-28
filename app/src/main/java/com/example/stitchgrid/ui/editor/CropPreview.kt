package com.example.stitchgrid.ui.editor

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import com.example.stitchgrid.domain.CropMargins
import com.example.stitchgrid.domain.CropSide
import com.example.stitchgrid.domain.PaletteColor
import com.example.stitchgrid.ui.grid.rememberGridColors
import kotlin.math.abs
import kotlin.math.min
import kotlin.math.roundToInt

/** How many cells around the pattern are shown, so edges can be dragged outwards to add cells. */
private const val VIEW_PAD = 10
private const val GRAB_PX = 48f
private const val HANDLE_PX = 14f

/**
 * Shows the pattern with a crop frame. Dragging an edge of the frame moves it by whole cells:
 * outside the pattern adds empty cells, inside removes cells.
 */
@Composable
fun CropPreview(
    width: Int,
    height: Int,
    cells: ShortArray,
    palette: List<PaletteColor>,
    margins: CropMargins,
    onMargins: (CropMargins) -> Unit,
    modifier: Modifier = Modifier,
    bracelet: Boolean = false,
) {
    // A bracelet row is half a cell high: its knots are diamonds that interlock.
    val rowUnit = if (bracelet) 0.5f else 1f
    val colors = rememberGridColors()
    val argb = remember(palette) { palette.map { Color(it.argb) } }
    var grabbed by remember { mutableStateOf<CropSide?>(null) }
    var canvasSize by remember { mutableStateOf(Size.Zero) }
    val currentMargins by rememberUpdatedState(margins)

    fun cellPx(): Float = min(canvasSize.width / (width + 2 * VIEW_PAD), canvasSize.height / ((height + 2 * VIEW_PAD) * rowUnit))
    fun originX(cell: Float) = (canvasSize.width - width * cell) / 2f
    fun originY(cell: Float) = (canvasSize.height - height * rowUnit * cell) / 2f

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .pointerInput(width, height) {
                detectDragGestures(
                    onDragStart = { start ->
                        val cell = cellPx()
                        if (cell <= 0f) return@detectDragGestures
                        val m = currentMargins
                        val ox = originX(cell)
                        val oy = originY(cell)
                        val edges = listOf(
                            CropSide.LEFT to abs(start.x - (ox - m.left * cell)),
                            CropSide.RIGHT to abs(start.x - (ox + (width + m.right) * cell)),
                            CropSide.TOP to abs(start.y - (oy - m.top * rowUnit * cell)),
                            CropSide.BOTTOM to abs(start.y - (oy + (height + m.bottom) * rowUnit * cell)),
                        )
                        val nearest = edges.minByOrNull { it.second }
                        grabbed = nearest?.takeIf { it.second <= GRAB_PX }?.first
                    },
                    onDragEnd = { grabbed = null },
                    onDragCancel = { grabbed = null },
                ) { change, _ ->
                    val side = grabbed ?: return@detectDragGestures
                    val cell = cellPx()
                    if (cell <= 0f) return@detectDragGestures
                    val cx = (change.position.x - originX(cell)) / cell
                    val cy = (change.position.y - originY(cell)) / cell / rowUnit
                    val value = when (side) {
                        CropSide.LEFT -> (-cx).roundToInt()
                        CropSide.RIGHT -> (cx - width).roundToInt()
                        CropSide.TOP -> (-cy).roundToInt()
                        CropSide.BOTTOM -> (cy - height).roundToInt()
                    }.coerceIn(-(VIEW_PAD + width + height), VIEW_PAD)
                    onMargins(currentMargins.with(side, value, width, height))
                    change.consume()
                }
            },
    ) {
        canvasSize = size
        val cell = cellPx()
        if (cell <= 0f) return@Canvas
        val ox = originX(cell)
        val oy = originY(cell)
        val m = margins
        val frameLeft = ox - m.left * cell
        val frameTop = oy - m.top * rowUnit * cell
        val frameW = (width + m.left + m.right) * cell
        val frameH = (height + m.top + m.bottom) * rowUnit * cell

        drawRect(colors.empty.copy(alpha = 0.5f), Offset(frameLeft, frameTop), Size(frameW, frameH))
        drawRect(colors.empty, Offset(ox, oy), Size(width * cell, height * rowUnit * cell))
        if (bracelet) drawDiamonds(width, height, cells, argb, ox, oy, cell, colors.empty)
        else for (y in 0 until height) {
            var x = 0
            while (x < width) {
                val v = cells[y * width + x].toInt()
                if (v <= 0 || v > argb.size) {
                    x++
                    continue
                }
                var end = x + 1
                while (end < width && cells[y * width + end].toInt() == v) end++
                drawRect(argb[v - 1], Offset(ox + x * cell, oy + y * cell), Size((end - x) * cell, cell))
                x = end
            }
        }
        drawRect(colors.outline, Offset(ox, oy), Size(width * cell, height * rowUnit * cell), style = Stroke(1f))

        // Dim everything outside the frame.
        val dim = Color.Black.copy(alpha = 0.55f)
        drawRect(dim, Offset.Zero, Size(size.width, frameTop.coerceIn(0f, size.height)))
        val frameBottom = (frameTop + frameH).coerceIn(0f, size.height)
        drawRect(dim, Offset(0f, frameBottom), Size(size.width, size.height - frameBottom))
        val top = frameTop.coerceIn(0f, size.height)
        val left = frameLeft.coerceIn(0f, size.width)
        val right = (frameLeft + frameW).coerceIn(0f, size.width)
        drawRect(dim, Offset(0f, top), Size(left, frameBottom - top))
        drawRect(dim, Offset(right, top), Size(size.width - right, frameBottom - top))

        drawRect(colors.accent, Offset(frameLeft, frameTop), Size(frameW, frameH), style = Stroke(3f))
        val midX = frameLeft + frameW / 2f
        val midY = frameTop + frameH / 2f
        listOf(
            Offset(frameLeft, midY), Offset(frameLeft + frameW, midY),
            Offset(midX, frameTop), Offset(midX, frameTop + frameH),
        ).forEach { drawCircle(colors.accent, HANDLE_PX, it) }
    }
}

/** The knots of a bracelet as diamonds: odd rows sit half a knot to the right and have one knot less. */
internal fun DrawScope.drawDiamonds(
    width: Int,
    height: Int,
    cells: ShortArray,
    argb: List<Color>,
    ox: Float,
    oy: Float,
    cell: Float,
    blank: Color,
) {
    val half = cell / 2f
    for (y in 0 until height) {
        val odd = y % 2 == 1
        for (x in 0 until (if (odd) width - 1 else width)) {
            val v = cells[y * width + x].toInt()
            val cx = ox + (x + 0.5f + if (odd) 0.5f else 0f) * cell
            val cy = oy + (0.5f * y + 0.5f) * cell
            val path = Path().apply {
                moveTo(cx, cy - half)
                lineTo(cx + half, cy)
                lineTo(cx, cy + half)
                lineTo(cx - half, cy)
                close()
            }
            drawPath(path, if (v in 1..argb.size) argb[v - 1] else blank.copy(alpha = 0.6f))
            drawPath(path, Color.Black.copy(alpha = 0.25f), style = Stroke(1f))
        }
    }
}
