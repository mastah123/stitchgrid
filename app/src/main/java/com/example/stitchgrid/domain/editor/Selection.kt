package com.example.stitchgrid.domain.editor

import kotlin.math.max
import kotlin.math.min

/**
 * A rectangle of cells. Both corners are included, and x0 <= x1, y0 <= y1. With a [mask] only some
 * cells of the rectangle are selected (a region picked by fill-select): it has one entry per cell
 * of the rectangle, row by row.
 */
class Selection(
    val x0: Int,
    val y0: Int,
    val x1: Int,
    val y1: Int,
    val mask: BooleanArray? = null,
) {
    val width: Int get() = x1 - x0 + 1
    val height: Int get() = y1 - y0 + 1

    init {
        require(mask == null || mask.size == width * height) { "Mask does not match the rectangle" }
    }

    fun contains(x: Int, y: Int): Boolean =
        x in x0..x1 && y in y0..y1 && (mask == null || mask[(y - y0) * width + (x - x0)])

    fun shifted(dx: Int, dy: Int): Selection = Selection(x0 + dx, y0 + dy, x1 + dx, y1 + dy, mask)

    /** The same rectangle with another [mask]. */
    fun withMask(mask: BooleanArray?): Selection = Selection(x0, y0, x1, y1, mask)

    /** Number of selected cells. */
    val count: Int get() = mask?.count { it } ?: (width * height)

    /** One entry per cell of a [gridWidth] x [gridHeight] grid: true where selected. */
    fun toGrid(gridWidth: Int, gridHeight: Int): BooleanArray {
        val out = BooleanArray(gridWidth * gridHeight)
        for (y in y0..y1) {
            for (x in x0..x1) {
                if (x in 0 until gridWidth && y in 0 until gridHeight && contains(x, y)) out[y * gridWidth + x] = true
            }
        }
        return out
    }

    override fun equals(other: Any?): Boolean =
        other is Selection && x0 == other.x0 && y0 == other.y0 && x1 == other.x1 && y1 == other.y1 &&
            (mask contentEquals other.mask)

    override fun hashCode(): Int = ((x0 * 31 + y0) * 31 + x1) * 31 + y1 + (mask?.contentHashCode() ?: 0)

    override fun toString(): String = "Selection($x0,$y0 - $x1,$y1${if (mask != null) ", masked" else ""})"

    companion object {
        /**
         * The selection made of the cells marked in [grid] (one entry per cell), or null when none is
         * marked. Its rectangle is the smallest one around them.
         */
        fun fromGrid(grid: BooleanArray, gridWidth: Int, gridHeight: Int): Selection? {
            var x0 = gridWidth
            var y0 = gridHeight
            var x1 = -1
            var y1 = -1
            for (i in grid.indices) {
                if (!grid[i]) continue
                val x = i % gridWidth
                val y = i / gridWidth
                if (x < x0) x0 = x
                if (x > x1) x1 = x
                if (y < y0) y0 = y
                if (y > y1) y1 = y
            }
            if (x1 < 0) return null
            val w = x1 - x0 + 1
            val h = y1 - y0 + 1
            val mask = BooleanArray(w * h) { grid[(y0 + it / w) * gridWidth + x0 + it % w] }
            return Selection(x0, y0, x1, y1, if (mask.all { it }) null else mask)
        }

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
