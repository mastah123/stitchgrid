package com.example.stitchgrid.domain.editor

/** Finds the cells for a one-cell outline around a drawing. */
object Outline {
    /**
     * The empty cells that touch a filled cell, sides and corners included, and that [allowed] accepts.
     * Cells outside the grid cannot be outlined.
     */
    fun around(cells: ShortArray, width: Int, height: Int, allowed: (Int, Int) -> Boolean): List<Int> {
        val out = ArrayList<Int>()
        for (y in 0 until height) {
            for (x in 0 until width) {
                if (cells[y * width + x] != 0.toShort() || !allowed(x, y)) continue
                if (touchesFilled(cells, width, height, x, y)) out.add(y * width + x)
            }
        }
        return out
    }

    private fun touchesFilled(cells: ShortArray, width: Int, height: Int, x: Int, y: Int): Boolean {
        for (dy in -1..1) {
            for (dx in -1..1) {
                if (dx == 0 && dy == 0) continue
                val nx = x + dx
                val ny = y + dy
                if (nx in 0 until width && ny in 0 until height && cells[ny * width + nx] != 0.toShort()) return true
            }
        }
        return false
    }
}
