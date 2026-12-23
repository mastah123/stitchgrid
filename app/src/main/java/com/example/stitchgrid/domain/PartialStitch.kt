package com.example.stitchgrid.domain

import kotlinx.serialization.Serializable

/** Which part of a cell a partial stitch covers. */
@Serializable
enum class PartialKind {
    HALF_SLASH,
    HALF_BACKSLASH,
    QUARTER_TOP_LEFT,
    QUARTER_TOP_RIGHT,
    QUARTER_BOTTOM_LEFT,
    QUARTER_BOTTOM_RIGHT,
    ;

    /** The kind as seen in a left-right mirror. */
    fun flippedHorizontally(): PartialKind = when (this) {
        HALF_SLASH -> HALF_BACKSLASH
        HALF_BACKSLASH -> HALF_SLASH
        QUARTER_TOP_LEFT -> QUARTER_TOP_RIGHT
        QUARTER_TOP_RIGHT -> QUARTER_TOP_LEFT
        QUARTER_BOTTOM_LEFT -> QUARTER_BOTTOM_RIGHT
        QUARTER_BOTTOM_RIGHT -> QUARTER_BOTTOM_LEFT
    }

    /** The kind as seen in a top-bottom mirror. */
    fun flippedVertically(): PartialKind = when (this) {
        HALF_SLASH -> HALF_BACKSLASH
        HALF_BACKSLASH -> HALF_SLASH
        QUARTER_TOP_LEFT -> QUARTER_BOTTOM_LEFT
        QUARTER_BOTTOM_LEFT -> QUARTER_TOP_LEFT
        QUARTER_TOP_RIGHT -> QUARTER_BOTTOM_RIGHT
        QUARTER_BOTTOM_RIGHT -> QUARTER_TOP_RIGHT
    }
}

/** A half or quarter stitch inside the cell at ([x], [y]). */
@Serializable
data class PartialStitch(
    val x: Int,
    val y: Int,
    val kind: PartialKind,
    val colorIndex: Int,
    /** The layer this stitch belongs to (0 is the bottom layer). */
    val layer: Int = 0,
)
