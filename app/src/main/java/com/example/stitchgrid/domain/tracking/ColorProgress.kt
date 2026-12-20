package com.example.stitchgrid.domain.tracking

import com.example.stitchgrid.domain.ProgressBits

/** How many full stitches of one color there are, and how many of them are done. */
data class ColorCount(val colorIndex: Int, val total: Int, val done: Int) {
    val percent: Int get() = if (total == 0) 0 else done * 100 / total
}

object ColorProgress {
    /**
     * Counts full stitches per palette color (cell value = color index + 1) and how many are
     * ticked in [progress]. Colors without stitches are included with zero. Half and quarter
     * stitches are not counted.
     */
    fun compute(cells: ShortArray, paletteSize: Int, progress: ByteArray): List<ColorCount> {
        val total = IntArray(paletteSize)
        val done = IntArray(paletteSize)
        for (i in cells.indices) {
            val index = cells[i] - 1
            if (index !in 0 until paletteSize) continue
            total[index]++
            if (ProgressBits.isSet(progress, i)) done[index]++
        }
        return List(paletteSize) { ColorCount(it, total[it], done[it]) }
    }
}
