package com.example.stitchgrid.ui.grid

import com.example.stitchgrid.domain.BraceletStrip
import android.graphics.Paint
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import com.example.stitchgrid.domain.BraceletTriangles
import com.example.stitchgrid.domain.ColorMath
import com.example.stitchgrid.domain.export.KnotArrowShape
import com.example.stitchgrid.domain.export.KnotChart
import com.example.stitchgrid.domain.export.KnotKind
import com.example.stitchgrid.domain.export.KnotEdges
import com.example.stitchgrid.domain.export.KnotInstructions
import kotlin.math.ceil
import kotlin.math.max

/** Odd rows of a bracelet sit half a knot to the right, like the knots of a real chart. */
fun braceletShift(row: Int): Float = if (row % 2 == 1) 0.5f else 0f

/** How many knots a bracelet row has: every second row has one fewer. */
fun braceletKnots(gridWidth: Int, row: Int): Int = if (row % 2 == 0) gridWidth else gridWidth - 1

/** The width of a bracelet picture in knots: the board with its half knot, the gap and the finished-look strip. */
fun braceletLayoutWidth(gridWidth: Int): Int = ceil(gridWidth + 0.5f + BRACELET_STRIP_GAP + gridWidth + STRIP_MARGIN).toInt()

/** Room above the knots, in knots: the string tags and the start of the strings. */
@Suppress("UNUSED_PARAMETER")
fun braceletPadTop(gridWidth: Int, rows: Int): Float = 1.4f

/** Room below the knots, in knots: the end of the strings and their tags. */
const val BRACELET_PAD_BOTTOM = 1.2f

/** The height of the whole bracelet picture in whole knots, with the room above and below. */
fun braceletLayoutHeight(gridWidth: Int, rows: Int): Int = ceil(rows + braceletPadTop(gridWidth, rows) + BRACELET_PAD_BOTTOM).toInt()

/** How many times the finished-look strip shows the pattern, one above the other. */
const val BRACELET_STRIP_STACKS = 2

/** The gap between the board and the finished-look strip, in knots. */
const val BRACELET_STRIP_GAP = 0.8f
private const val WHITE_ARGB = 0xFFFFFFFF.toInt()
private const val OPAQUE = 0xFF000000.toInt()
private const val STRIP_MARGIN = 0.2f
private const val ARROW_MIN_CELL_PX = 16f

/**
 * Draws a bracelet as knots: round knots in rows that are moved half a knot against each other. With a [chart]
 * the strings are drawn as bands between them, every knot shows its arrow, the strings have lettered tags and the
 * finished look is shown as a strip beside the board. Without a chart (not made yet, or the drawing can not be knotted)
 * thin lines join the knots instead.
 */
fun DrawScope.drawBraceletGrid(
    viewport: Viewport,
    gridWidth: Int,
    gridHeight: Int,
    cells: ShortArray,
    visuals: PaletteVisuals,
    showGrid: Boolean,
    colors: GridColors,
    chart: KnotChart?,
    pinned: Set<Int>,
    triangles: Map<Int, Int> = emptyMap(),
) {
    val cell = viewport.cellPx
    val ox = viewport.offset.x
    val top = viewport.offset.y
    val padTop = braceletPadTop(gridWidth, gridHeight)
    val oy = top + padTop * cell
    val board = Size((gridWidth + 0.5f) * cell, gridHeight * cell)
    drawRect(colors.outside, topLeft = Offset(ox, oy), size = board)

    fun centerX(x: Int, row: Int) = ox + (x + 0.5f + braceletShift(row)) * cell
    fun centerY(row: Int) = oy + (row + 0.5f) * cell

    val firstRow = max(0, (-oy / cell).toInt() - 1)
    val lastRow = minOf(gridHeight - 1, ((size.height - oy) / cell).toInt() + 1)
    val usable = chart != null && chart.rows == gridHeight && chart.strings == 2 * gridWidth

    if (usable && chart != null) {
        drawStrip(chart, cells, ox + (gridWidth + 0.5f + BRACELET_STRIP_GAP) * cell, oy, cell, gridWidth, colors, visuals, triangles)
        // A string that is white in the chart is blank, unless the palette has white: it shows like a blank knot.
        val whiteIsBlank = visuals.colors.none { (it.toArgb() or OPAQUE) == WHITE_ARGB }
        drawBands(chart, ox, oy, cell, padTop, colors, whiteIsBlank)
        drawTags(chart, ox, top, oy, cell, padTop, pinned, colors)
    } else if (showGrid && cell >= 6f) {
        for (row in firstRow..minOf(lastRow, gridHeight - 2)) {
            for (x in 0 until braceletKnots(gridWidth, row)) {
                for (side in intArrayOf(-1, 1)) {
                    val targetX = (centerX(x, row) - ox) / cell + side * 0.5f
                    val t = Math.round(targetX - 0.5f - braceletShift(row + 1))
                    if (t < 0 || t >= braceletKnots(gridWidth, row + 1)) continue
                    drawLine(
                        color = colors.line,
                        start = Offset(centerX(x, row), centerY(row)),
                        end = Offset(centerX(t, row + 1), centerY(row + 1)),
                        strokeWidth = max(1.5f, cell * 0.12f),
                    )
                }
            }
        }
    }

    val radius = cell * 0.43f
    // Without a color anywhere there is nothing to tie yet, so no arrows.
    val arrow = if (usable && cell >= ARROW_MIN_CELL_PX && cells.any { it.toInt() != 0 }) chart else null
    val arrowOf = arrow?.knots?.associateBy { it.row * 1000 + it.slot }
    for (row in firstRow..lastRow) {
        for (x in 0 until braceletKnots(gridWidth, row)) {
            val v = cells[row * gridWidth + x].toInt()
            val center = Offset(centerX(x, row), centerY(row))
            if (center.x < -cell || center.x > size.width + cell) continue
            val fill = if (v in 1..visuals.colors.size) visuals.colors[v - 1] else colors.empty
            drawCircle(color = fill, radius = radius, center = center)
            drawCircle(color = colors.outline, radius = radius, center = center, style = Stroke(width = max(1.5f, cell * 0.05f)))
            if (arrowOf != null && arrow != null) {
                val slot = if (row % 2 == 0) 2 * x else 2 * x + 1
                val knot = arrowOf[row * 1000 + slot] ?: continue
                val ink = if (ColorMath.isLight(fill.toArgb())) Color.Black else Color.White
                drawKnotArrow(center, cell, knot.kind, true, ink) // only the four bent arrows exist
            }
        }
    }
    // With the strings drawn the board needs no frame.
    if (!usable) drawRect(colors.outline, topLeft = Offset(ox, oy), size = board, style = Stroke(width = 2f))
}

/**
 * The finished look, lying beside the board with its first row at the top: every knot is a diamond, so the
 * rows meet in zigzags, and in every second row the outer strings show as half diamonds at the two edges.
 */
private fun DrawScope.drawStrip(
    chart: KnotChart,
    cells: ShortArray,
    left: Float,
    top: Float,
    cell: Float,
    gridWidth: Int,
    colors: GridColors,
    visuals: PaletteVisuals,
    triangles: Map<Int, Int>,
) {
    // Blank knots are left out. A string that is white in the chart is blank too, unless the palette has white.
    val whiteIsBlank = visuals.colors.none { (it.toArgb() or OPAQUE) == WHITE_ARGB }
    val half = cell / 2f
    val edges = KnotEdges.of(chart)
    val line = max(1f, cell * 0.04f)
    fun diamond(cx: Float, cy: Float, fill: Int?) {
        val path = Path().apply {
            moveTo(cx, cy - half)
            lineTo(cx + half, cy)
            lineTo(cx, cy + half)
            lineTo(cx - half, cy)
            close()
        }
        if (fill != null) drawPath(path, Color(fill))
        drawPath(path, colors.outline, style = Stroke(width = line, join = StrokeJoin.Round))
    }
    fun triangle(x: Float, cy: Float, toRight: Boolean, fill: Int?) {
        val tip = if (toRight) x + half else x - half
        val path = Path().apply {
            moveTo(x, cy - half)
            lineTo(tip, cy)
            lineTo(x, cy + half)
            close()
        }
        if (fill != null) drawPath(path, Color(fill))
        drawPath(path, colors.outline, style = Stroke(width = line, join = StrokeJoin.Round))
    }
    // Cut straight through the middle of the first and the last row of knots, with a line round the strip.
    val cutTop = top + half
    val period = BraceletStrip.period(cells, gridWidth, chart.rows)
    val cutBottom = top + (((BRACELET_STRIP_STACKS - 1) * period + chart.rows - 1) * 0.5f + 0.5f) * cell
    drawContext.canvas.save()
    drawContext.canvas.clipRect(left, cutTop, left + gridWidth * cell, cutBottom)
    for (stack in 0 until BRACELET_STRIP_STACKS) {
        val shiftY = stack * period * 0.5f * cell
        for (k in chart.knots) {
            val x = if (k.row % 2 == 0) k.slot / 2 else (k.slot - 1) / 2
            val blank = cells[k.row * gridWidth + x].toInt() == 0
            diamond(left + (x + 0.5f + braceletShift(k.row)) * cell, shiftY + top + (k.row * 0.5f + 0.5f) * cell, if (blank) null else k.argb)
        }
        for (row in 1 until chart.rows step 2) {
            val cy = shiftY + top + (row * 0.5f + 0.5f) * cell
            triangle(left, cy, true, triangles[BraceletTriangles.key(row, false)] ?: edges.left[row].takeUnless { whiteIsBlank && it == WHITE_ARGB })
            triangle(left + gridWidth * cell, cy, false, triangles[BraceletTriangles.key(row, true)] ?: edges.right[row].takeUnless { whiteIsBlank && it == WHITE_ARGB })
        }
    }
    drawContext.canvas.restore()
    drawRect(colors.outline, Offset(left, cutTop), Size(gridWidth * cell, cutBottom - cutTop), style = Stroke(width = line * 2f))
}

/** Every string as one thick outlined band through the knots it is tied in. */
private fun DrawScope.drawBands(chart: KnotChart, ox: Float, oy: Float, cell: Float, padTop: Float, colors: GridColors, whiteIsBlank: Boolean) {
    val half = cell / 2f
    fun slotX(slot: Int) = ox + (slot + 0.5f) * half
    val startY = oy - 0.55f * cell
    val endY = oy + chart.rows * cell + 0.45f * cell
    val points = Array(chart.strings) { ArrayList<Offset>() }
    for (s in 0 until chart.strings) points[s].add(Offset(slotX(s), startY))
    val slots = IntArray(chart.strings) { it }
    val byRow = chart.knots.groupBy { it.row }
    for (row in 0 until chart.rows) {
        val cy = oy + (row + 0.5f) * cell
        if (row % 2 == 1) {
            for (slot in intArrayOf(0, chart.strings - 1)) points[slots[slot]].add(Offset(slotX(slot), cy))
        }
        for (k in byRow[row].orEmpty()) {
            val cx = ox + (k.slot + 1) * half
            for (string in intArrayOf(slots[k.slot], slots[k.slot + 1])) points[string].add(Offset(cx, cy))
            if (k.kind.swaps) slots[k.slot] = slots[k.slot + 1].also { slots[k.slot + 1] = slots[k.slot] }
        }
    }
    for (slot in 0 until chart.strings) points[slots[slot]].add(Offset(slotX(slot), endY))

    val band = cell * 0.2f
    val outline = max(1f, cell * 0.03f)
    for (s in 0 until chart.strings) {
        val path = Path()
        val p = points[s]
        path.moveTo(p[0].x, p[0].y)
        for (i in 1 until p.size) path.lineTo(p[i].x, p[i].y)
        drawPath(path, colors.outline, style = Stroke(width = band + 2 * outline, cap = StrokeCap.Round, join = StrokeJoin.Round))
        val blank = whiteIsBlank && chart.stringColors[s] == WHITE_ARGB
        drawPath(path, if (blank) colors.empty else Color(chart.stringColors[s]), style = Stroke(width = band, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

/** The lettered tags at the ends of the strings; the start colors of the top ones can be fixed by touch. */
private fun DrawScope.drawTags(
    chart: KnotChart,
    ox: Float,
    top: Float,
    oy: Float,
    cell: Float,
    padTop: Float,
    pinned: Set<Int>,
    colors: GridColors,
) {
    val half = cell / 2f
    val tagHalf = cell * 0.2f
    val tagHeight = cell * 0.5f
    val slots = IntArray(chart.strings) { it }
    val byRow = chart.knots.groupBy { it.row }
    for (row in 0 until chart.rows) {
        for (k in byRow[row].orEmpty()) {
            if (k.kind.swaps) slots[k.slot] = slots[k.slot + 1].also { slots[k.slot + 1] = slots[k.slot] }
        }
    }
    val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
        textSize = cell * 0.3f
        color = colors.text.toArgb()
    }
    val canvas = drawContext.canvas.nativeCanvas
    val topTagY = oy - 1.05f * cell
    val bottomTagY = oy + chart.rows * cell + 0.55f * cell
    for (slot in 0 until chart.strings) {
        val x = ox + (slot + 0.5f) * half
        for ((y, string) in listOf(topTagY to slot, bottomTagY to slots[slot])) {
            val at = Offset(x - tagHalf, y)
            val size = Size(tagHalf * 2, tagHeight)
            val corner = androidx.compose.ui.geometry.CornerRadius(tagHalf, tagHalf)
            drawRoundRect(colors.label, at, size, corner)
            val fixed = y == topTagY && string in pinned
            drawRoundRect(
                if (fixed) colors.accent else colors.outline,
                at,
                size,
                corner,
                style = Stroke(width = if (fixed) max(2.5f, cell * 0.07f) else 1.5f),
            )
            canvas.drawText(KnotInstructions.colorLetter(chart, string), x, y + tagHeight * 0.72f, paint)
        }
    }
}

/** An arrow like those on the online charts: sideways for Alpha, down to the side for Normal; see [KnotArrowShape]. */
private fun DrawScope.drawKnotArrow(center: Offset, cell: Float, kind: KnotKind, tilted: Boolean, ink: Color) {
    val width = max(1.5f, cell * 0.07f)
    for (l in KnotArrowShape.lines(kind, tilted)) {
        drawLine(
            ink,
            Offset(center.x + l[0] * cell, center.y + l[1] * cell),
            Offset(center.x + l[2] * cell, center.y + l[3] * cell),
            strokeWidth = width,
            cap = StrokeCap.Round,
        )
    }
}
