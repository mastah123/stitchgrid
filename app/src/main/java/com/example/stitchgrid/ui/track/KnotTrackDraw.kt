package com.example.stitchgrid.ui.track

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import com.example.stitchgrid.domain.export.ThreadKnotChart
import com.example.stitchgrid.ui.grid.Viewport
import com.example.stitchgrid.ui.grid.visibleCells
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

private const val DETAIL_CELL_PX = 8f
private const val ARROW_CELL_PX = 14f
private val OUTLINE = Color(0xFF333333)
private val RAIL = Color(0xFFEEEEEE)
private val RAIL_EDGE = Color(0xFF777777)

/** The knot grid: thin rails between the knots, the thread from run to run, and a knot with an arrow for every cell. */
fun DrawScope.drawThreadKnots(viewport: Viewport, chart: ThreadKnotChart) {
    val c = viewport.cellPx
    val ox = viewport.offset.x
    val oy = viewport.offset.y
    val range = visibleCells(viewport, chart.width, chart.rows)
    if (range.isEmpty) return
    if (c < DETAIL_CELL_PX) {
        for (y in range.y0 until range.y1) {
            for (x in range.x0 until range.x1) {
                drawRect(Color(chart.argbAt(y, x)), Offset(ox + x * c, oy + y * c), Size(c, c))
            }
        }
        return
    }
    fun cx(column: Int) = ox + (column + 0.5f) * c
    fun cy(row: Int) = oy + (row + 0.5f) * c

    val rail = max(1f, c * 0.14f)
    for (row in range.y0 until range.y1) {
        drawLine(RAIL_EDGE, Offset(cx(0), cy(row)), Offset(cx(chart.width - 1), cy(row)), strokeWidth = rail + 2f)
        drawLine(RAIL, Offset(cx(0), cy(row)), Offset(cx(chart.width - 1), cy(row)), strokeWidth = rail)
    }
    val band = c * 0.26f
    for (link in chart.links) {
        if (max(link.fromRow, link.toRow) < range.y0 || min(link.fromRow, link.toRow) >= range.y1) continue
        val from = Offset(cx(link.fromColumn), cy(link.fromRow))
        val to = Offset(cx(link.toColumn), cy(link.toRow))
        drawLine(OUTLINE, from, to, strokeWidth = band + 2f)
        drawLine(Color(chart.colors[link.thread]), from, to, strokeWidth = band)
    }
    val size = Size(c * 0.68f, c * 0.84f)
    val edge = Stroke(width = max(1f, c * 0.05f))
    val arrow = Stroke(width = max(1.5f, c * 0.07f))
    for (y in range.y0 until range.y1) {
        val d = if (chart.rightwards(y)) 1f else -1f
        for (x in range.x0 until range.x1) {
            val color = Color(chart.argbAt(y, x))
            val topLeft = Offset(cx(x) - size.width / 2f, cy(y) - size.height / 2f)
            drawOval(color, topLeft, size)
            drawOval(OUTLINE, topLeft, size, style = edge)
            if (c >= ARROW_CELL_PX) {
                val ink = if (color.luminance() < 0.4f) Color.White else Color.Black
                val tip = cx(x) + d * c * 0.22f
                drawLine(ink, Offset(cx(x) - d * c * 0.22f, cy(y)), Offset(tip, cy(y)), strokeWidth = arrow.width)
                drawLine(ink, Offset(tip, cy(y)), Offset(tip - d * c * 0.13f, cy(y) - abs(c) * 0.13f), strokeWidth = arrow.width)
                drawLine(ink, Offset(tip, cy(y)), Offset(tip - d * c * 0.13f, cy(y) + abs(c) * 0.13f), strokeWidth = arrow.width)
            }
        }
    }
}
