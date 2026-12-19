package com.example.stitchgrid.domain.tracking

import kotlin.math.max
import kotlin.math.min

/**
 * Row order for following a pattern. Rows are stored top to bottom (y = 0 is the top row);
 * with [fromBottom] the bottom row is row 1 and work moves up.
 */
object ReadingOrder {

    /** The 1-based row number shown to the person for row [y]. */
    fun rowNumber(y: Int, height: Int, fromBottom: Boolean): Int = if (fromBottom) height - y else y + 1

    /** The row worked after [y], or [y] itself on the last row. */
    fun nextRow(y: Int, height: Int, fromBottom: Boolean): Int =
        if (fromBottom) max(0, y - 1) else min(height - 1, y + 1)

    /** The row worked before [y], or [y] itself on the first row. */
    fun previousRow(y: Int, height: Int, fromBottom: Boolean): Int =
        if (fromBottom) min(height - 1, y + 1) else max(0, y - 1)

    /** True when stitches in this row are worked from left to right. */
    fun movesRight(rowNumber: Int, direction: ReadingDirection): Boolean = when (direction) {
        ReadingDirection.LEFT_TO_RIGHT -> true
        ReadingDirection.RIGHT_TO_LEFT -> false
        ReadingDirection.ALTERNATING -> rowNumber % 2 == 1
    }
}
