package com.example.stitchgrid.ui.grid

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import kotlin.math.max

/** Odd rows of a bracelet sit half a knot to the right, like the knots of a real chart. */
fun braceletShift(row: Int): Float = if (row % 2 == 1) 0.5f else 0f

/** How many knots a bracelet row has: every second row has one fewer. */
fun braceletKnots(gridWidth: Int, row: Int): Int = if (row % 2 == 0) gridWidth else gridWidth - 1

/** The width of a bracelet board in knots: the half knot that the odd rows are moved is added. */
fun braceletLayoutWidth(gridWidth: Int): Int = gridWidth + 1

/**
 * Draws a bracelet as knots: round knots in rows that are moved half a knot against each other, joined by the
 * lines the strings take between them. Only the visible rows are drawn.
 */
fun DrawScope.drawBraceletGrid(
    viewport: Viewport,
    gridWidth: Int,
    gridHeight: Int,
    cells: ShortArray,
    visuals: PaletteVisuals,
    showGrid: Boolean,
    colors: GridColors,
) {
    val cell = viewport.cellPx
    val ox = viewport.offset.x
    val oy = viewport.offset.y
    val board = Size((gridWidth + 0.5f) * cell, gridHeight * cell)
    drawRect(colors.outside, topLeft = Offset(ox, oy), size = board)

    val firstRow = max(0, ((-oy) / cell).toInt() - 1)
    val lastRow = minOf(gridHeight - 1, ((size.height - oy) / cell).toInt() + 1)
    if (firstRow > lastRow) return

    fun centerX(x: Int, row: Int) = ox + (x + 0.5f + braceletShift(row)) * cell
    fun centerY(row: Int) = oy + (row + 0.5f) * cell

    if (showGrid && cell >= 6f) {
        for (row in firstRow..minOf(lastRow, gridHeight - 2)) {
            for (x in 0 until braceletKnots(gridWidth, row)) {
                for (side in intArrayOf(-1, 1)) {
                    val targetX = (centerX(x, row) - ox) / cell + side * 0.5f
                    val t = (targetX - 0.5f - braceletShift(row + 1)).let { Math.round(it) }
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
    for (row in firstRow..lastRow) {
        for (x in 0 until braceletKnots(gridWidth, row)) {
            val v = cells[row * gridWidth + x].toInt()
            val center = Offset(centerX(x, row), centerY(row))
            if (center.x < -cell || center.x > size.width + cell) continue
            drawCircle(
                color = if (v in 1..visuals.colors.size) visuals.colors[v - 1] else colors.empty,
                radius = radius,
                center = center,
            )
            drawCircle(color = colors.outline, radius = radius, center = center, style = Stroke(width = max(1.5f, cell * 0.05f)))
        }
    }
    drawRect(colors.outline, topLeft = Offset(ox, oy), size = board, style = Stroke(width = 2f))
}
