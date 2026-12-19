package com.example.stitchgrid.ui.grid

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.example.stitchgrid.domain.PatternShape

/**
 * Covers the cells outside the board shape with the background, so a circle or hexagon board shows
 * as that shape. Does nothing for square boards. Call it right after [drawPatternGrid].
 */
fun DrawScope.drawOutsideShape(
    viewport: Viewport,
    gridWidth: Int,
    gridHeight: Int,
    shape: PatternShape,
    colors: GridColors,
) {
    if (shape == PatternShape.SQUARE) return
    val range = visibleCells(viewport, gridWidth, gridHeight)
    if (range.isEmpty) return
    val cell = viewport.cellPx
    for (y in range.y0 until range.y1) {
        var x = range.x0
        while (x < range.x1) {
            if (shape.contains(gridWidth, gridHeight, x, y)) {
                x++
                continue
            }
            var end = x + 1
            while (end < range.x1 && !shape.contains(gridWidth, gridHeight, end, y)) end++
            drawRect(
                color = colors.outside,
                topLeft = Offset(viewport.offset.x + x * cell, viewport.offset.y + y * cell),
                size = Size((end - x) * cell + 1f, cell + 1f),
            )
            x = end
        }
    }
}
