package com.example.stitchgrid.ui.grid

/**
 * Where a finger touched the grid. [x] and [y] are the cell, [cornerX] and [cornerY] the nearest
 * grid corner (0..width, 0..height), and [fx] and [fy] the exact position in cell units.
 */
data class GridTouch(
    val x: Int,
    val y: Int,
    val cornerX: Int,
    val cornerY: Int,
    val fx: Double,
    val fy: Double,
)
