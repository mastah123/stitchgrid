package com.example.stitchgrid.domain

import kotlin.math.abs
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * The outline of the board a pattern is made on. The grid is always a rectangle of cells; the
 * shape says which cells exist. Cells outside the shape can not be drawn on and never hold stitches.
 * Perler (fuse bead) boards come as squares, circles and hexagons.
 */
enum class PatternShape {
    SQUARE,
    CIRCLE,
    HEXAGON,

    /** A bracelet: every second row has one knot fewer, so its last cell does not exist. */
    BRACELET,
    ;

    /** True when the cell ([x], [y]) is part of the board. Cells outside the grid are not. */
    fun contains(width: Int, height: Int, x: Int, y: Int): Boolean {
        if (x !in 0 until width || y !in 0 until height) return false
        if (this == SQUARE) return true
        if (this == BRACELET) return y % 2 == 0 || x != width - 1
        // Distances from the centre as a fraction of the half width and half height (0 at the
        // centre, just under 1 at the edge), measured to the middle of the cell.
        val u = abs(x - (width - 1) / 2.0) / (width / 2.0)
        val v = abs(y - (height - 1) / 2.0) / (height / 2.0)
        return when (this) {
            CIRCLE -> u * u + v * v <= 1.0 + EPSILON
            // A flat-topped hexagon: the top and bottom edges are half as wide as the middle.
            else -> v <= 1.0 && u + v / 2.0 <= 1.0 + EPSILON
        }
    }

    /** The height that makes a regular-looking board of this shape for the given [width]. */
    fun heightFor(width: Int): Int = when (this) {
        SQUARE, CIRCLE, BRACELET -> width
        HEXAGON -> max(1, (width * HEX_RATIO).roundToInt())
    }

    companion object {
        private const val EPSILON = 1e-9
        private const val HEX_RATIO = 0.8660254037844386 // sqrt(3) / 2

        /** Unknown or missing names fall back to [SQUARE] so old data never crashes the app. */
        fun fromName(name: String): PatternShape = entries.firstOrNull { it.name == name } ?: SQUARE
    }
}
