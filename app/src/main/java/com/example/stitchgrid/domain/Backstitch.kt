package com.example.stitchgrid.domain

import kotlinx.serialization.Serializable

/**
 * A backstitch line between two grid corners.
 * Corner coordinates run from 0 to width (x) and 0 to height (y), so they sit on the
 * lines between cells rather than inside them.
 */
@Serializable
data class Backstitch(
    val x1: Int,
    val y1: Int,
    val x2: Int,
    val y2: Int,
    val colorIndex: Int,
    val done: Boolean = false,
    /** The layer this line belongs to (0 is the bottom layer). */
    val layer: Int = 0,
)
