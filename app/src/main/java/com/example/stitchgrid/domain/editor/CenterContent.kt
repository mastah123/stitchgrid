package com.example.stitchgrid.domain.editor

import com.example.stitchgrid.domain.Backstitch
import com.example.stitchgrid.domain.PartialStitch

/** Works out how far a drawing has to move to sit in the middle of the grid. */
object CenterContent {
    class Shift(val dx: Int, val dy: Int) {
        val isZero: Boolean get() = dx == 0 && dy == 0
    }

    /**
     * The move that centers everything in [cells], [partials] and [backstitches] (given as cells of one layer),
     * or null when there is nothing. An odd leftover space goes to the right and the bottom.
     */
    fun shiftFor(cells: ShortArray, width: Int, height: Int, partials: List<PartialStitch>, backstitches: List<Backstitch>): Shift? {
        var minX = Int.MAX_VALUE
        var minY = Int.MAX_VALUE
        var maxX = Int.MIN_VALUE
        var maxY = Int.MIN_VALUE
        fun take(x: Int, y: Int) {
            minX = minOf(minX, x)
            maxX = maxOf(maxX, x)
            minY = minOf(minY, y)
            maxY = maxOf(maxY, y)
        }
        for (i in cells.indices) if (cells[i] != 0.toShort()) take(i % width, i / width)
        for (p in partials) take(p.x, p.y)
        for (b in backstitches) {
            // A line runs between cell corners; the cells it touches are those next to it.
            take(minOf(b.x1, b.x2).coerceAtMost(width - 1), minOf(b.y1, b.y2).coerceAtMost(height - 1))
            take((maxOf(b.x1, b.x2) - 1).coerceAtLeast(0), (maxOf(b.y1, b.y2) - 1).coerceAtLeast(0))
        }
        if (minX == Int.MAX_VALUE) return null
        return Shift((width - (maxX - minX + 1)) / 2 - minX, (height - (maxY - minY + 1)) / 2 - minY)
    }
}
