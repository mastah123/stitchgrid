package com.example.stitchgrid.domain

import kotlin.math.floor
import kotlin.math.roundToInt

/**
 * The finished look of a bracelet as a lattice of diamonds, in knot units from the strip's top left: the strip
 * runs down, every knot is a diamond of one unit, and the rows meet in zigzags. A knot of row r and column x has
 * its center at (x + 0.5 + shift, 0.5 r + 0.5), where odd rows are moved half a unit. In odd rows the outer
 * strings show as half diamonds at the two edges.
 */
object BraceletStrip {

    /**
     * How many rows apart the stacked copies of the pattern lie. A pattern with an odd number of rows that ends with
     * the row it starts with joins its copies on that row (one shared row); otherwise the copies follow each other.
     */
    fun period(cells: ShortArray, width: Int, rows: Int): Int {
        if (rows < 3 || rows % 2 == 0 || cells.size < rows * width) return rows
        for (x in 0 until width) if (cells[x] != cells[(rows - 1) * width + x]) return rows
        return rows - 1
    }


    /** The knot (column, row) whose diamond holds the point ([sx], [sy]), or null. */
    fun knotAt(sx: Float, sy: Float, gridWidth: Int, rows: Int): Pair<Int, Int>? {
        val first = floor(2f * sy).toInt() - 2
        for (row in maxOf(0, first)..minOf(rows - 1, first + 3)) {
            val shift = if (row % 2 == 1) 0.5f else 0f
            val count = if (row % 2 == 0) gridWidth else gridWidth - 1
            val x = (sx - 0.5f - shift).roundToInt()
            if (x !in 0 until count) continue
            if (Math.abs(sx - (x + 0.5f + shift)) + Math.abs(sy - (0.5f * row + 0.5f)) <= 0.5f) return x to row
        }
        return null
    }

    /** The odd row and side (true for the right edge) whose half diamond holds the point, or null. */
    fun edgeAt(sx: Float, sy: Float, gridWidth: Int, rows: Int): Pair<Int, Boolean>? {
        if (sx < 0f || sx > gridWidth) return null
        val first = floor(2f * sy).toInt() - 2
        for (row in maxOf(1, first)..minOf(rows - 1, first + 3)) {
            if (row % 2 == 0) continue
            val dy = Math.abs(sy - (0.5f * row + 0.5f))
            if (sx + dy <= 0.5f) return row to false
            if (gridWidth - sx + dy <= 0.5f) return row to true
        }
        return null
    }
}
