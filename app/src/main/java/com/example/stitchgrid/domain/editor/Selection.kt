package com.example.stitchgrid.domain.editor

import kotlin.math.max
import kotlin.math.min

/** A rectangle of cells. Both corners are included, and x0 <= x1, y0 <= y1. */
data class Selection(val x0: Int, val y0: Int, val x1: Int, val y1: Int) {
    val width: Int get() = x1 - x0 + 1
    val height: Int get() = y1 - y0 + 1

    fun contains(x: Int, y: Int): Boolean = x in x0..x1 && y in y0..y1

    fun shifted(dx: Int, dy: Int): Selection = Selection(x0 + dx, y0 + dy, x1 + dx, y1 + dy)

    companion object {
        /** The rectangle between two corners in any order, kept inside a [gridWidth] x [gridHeight] grid. */
        fun between(ax: Int, ay: Int, bx: Int, by: Int, gridWidth: Int, gridHeight: Int): Selection {
            val lastX = gridWidth - 1
            val lastY = gridHeight - 1
            return Selection(
                x0 = min(ax, bx).coerceIn(0, lastX),
                y0 = min(ay, by).coerceIn(0, lastY),
                x1 = max(ax, bx).coerceIn(0, lastX),
                y1 = max(ay, by).coerceIn(0, lastY),
            )
        }
    }
}
