package com.example.stitchgrid.domain.export

import kotlin.math.max
import kotlin.math.min

/** Page and picture sizes for exports. Pure math, so it can be tested without a screen. */
object ChartLayout {
    /** A block of cells: columns [x0, x1) and rows [y0, y1). */
    data class Tile(val x0: Int, val y0: Int, val x1: Int, val y1: Int) {
        val columns: Int get() = x1 - x0
        val rows: Int get() = y1 - y0
    }

    /** Splits a grid into pages of at most [columnsPerPage] by [rowsPerPage] cells, left to right, top to bottom. */
    fun tiles(width: Int, height: Int, columnsPerPage: Int, rowsPerPage: Int): List<Tile> {
        require(columnsPerPage > 0 && rowsPerPage > 0) { "Page must hold at least one cell" }
        val out = ArrayList<Tile>()
        var y = 0
        while (y < height) {
            var x = 0
            while (x < width) {
                out.add(Tile(x, y, min(x + columnsPerPage, width), min(y + rowsPerPage, height)))
                x += columnsPerPage
            }
            y += rowsPerPage
        }
        return out
    }

    /** Pixels per cell for a PNG whose longer side (without margins) should stay within [maxSide]. */
    fun pngCellSize(width: Int, height: Int, maxSide: Int = 3000, minCell: Int = 4, maxCell: Int = 32): Int =
        (maxSide / max(width, height)).coerceIn(minCell, maxCell)

    /** How many items of [itemHeight] fit in [available] length; at least 1. */
    fun fit(available: Float, itemHeight: Float): Int = max(1, (available / itemHeight).toInt())
}
