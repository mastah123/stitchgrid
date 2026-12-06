package com.example.stitchgrid.domain.editor

import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

/** Cell sets for the line and rectangle tools. Points are not clipped to the grid. */
object Shapes {

    /** Bresenham line from ([x0], [y0]) to ([x1], [y1]), both ends included. */
    fun line(x0: Int, y0: Int, x1: Int, y1: Int): List<GridPoint> {
        val points = ArrayList<GridPoint>()
        var x = x0
        var y = y0
        val dx = abs(x1 - x0)
        val dy = -abs(y1 - y0)
        val sx = if (x0 < x1) 1 else -1
        val sy = if (y0 < y1) 1 else -1
        var err = dx + dy
        while (true) {
            points.add(GridPoint(x, y))
            if (x == x1 && y == y1) break
            val e2 = 2 * err
            if (e2 >= dy) {
                err += dy
                x += sx
            }
            if (e2 <= dx) {
                err += dx
                y += sy
            }
        }
        return points
    }

    /** The outline, or all cells when [filled], of the rectangle spanned by two corners. */
    fun rectangle(x0: Int, y0: Int, x1: Int, y1: Int, filled: Boolean): List<GridPoint> {
        val minX = min(x0, x1)
        val maxX = max(x0, x1)
        val minY = min(y0, y1)
        val maxY = max(y0, y1)
        val points = LinkedHashSet<GridPoint>()
        if (filled) {
            for (y in minY..maxY) for (x in minX..maxX) points.add(GridPoint(x, y))
        } else {
            for (x in minX..maxX) {
                points.add(GridPoint(x, minY))
                points.add(GridPoint(x, maxY))
            }
            for (y in minY..maxY) {
                points.add(GridPoint(minX, y))
                points.add(GridPoint(maxX, y))
            }
        }
        return points.toList()
    }
}
