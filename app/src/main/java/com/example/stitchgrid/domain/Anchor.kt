package com.example.stitchgrid.domain

/** Which side of the old pattern stays put when the grid is resized along one axis. */
enum class Anchor {
    START,
    CENTER,
    END,
    ;

    /** How far the old content moves in the new grid. Negative when the grid shrinks. */
    fun offset(oldLength: Int, newLength: Int): Int = when (this) {
        START -> 0
        CENTER -> Math.floorDiv(newLength - oldLength, 2)
        END -> newLength - oldLength
    }
}
