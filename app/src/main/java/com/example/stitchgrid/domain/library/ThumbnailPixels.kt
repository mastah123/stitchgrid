package com.example.stitchgrid.domain.library

import com.example.stitchgrid.domain.Pattern
import com.example.stitchgrid.domain.PatternShape

/** A small picture of a pattern: [argb] has [width] x [height] pixels, row by row. */
class Thumbnail(val width: Int, val height: Int, val argb: IntArray)

object ThumbnailPixels {
    const val EMPTY_COLOR: Int = 0xFFF2F2F2.toInt()

    /** Cells outside the board shape stay transparent. */
    const val OUTSIDE_COLOR: Int = 0
    const val DEFAULT_SIZE = 96

    /**
     * Draws [pattern] with whole pixels per cell so the picture stays crisp. Grids larger than
     * [target] cells use one pixel per cell. Cells with only a half or quarter stitch show that color.
     */
    fun render(pattern: Pattern, target: Int = DEFAULT_SIZE): Thumbnail {
        if (pattern.shape == PatternShape.BRACELET) return BraceletThumbnail.render(pattern, target * 2) // the diamonds need more pixels to look sharp
        val scale = (target / maxOf(pattern.width, pattern.height)).coerceAtLeast(1)
        val partialColor = HashMap<Int, Int>()
        for (p in pattern.visiblePartials) {
            if (p.x in 0 until pattern.width && p.y in 0 until pattern.height && p.colorIndex in pattern.palette.indices) {
                partialColor.putIfAbsent(p.y * pattern.width + p.x, opaque(pattern.palette[p.colorIndex].argb))
            }
        }
        val w = pattern.width * scale
        val h = pattern.height * scale
        val out = IntArray(w * h)
        for (cy in 0 until pattern.height) {
            for (cx in 0 until pattern.width) {
                val cell = cy * pattern.width + cx
                val value = pattern.cells[cell].toInt()
                val color = when {
                    !pattern.shape.contains(pattern.width, pattern.height, cx, cy) -> OUTSIDE_COLOR
                    value > 0 && value <= pattern.palette.size -> opaque(pattern.palette[value - 1].argb)
                    else -> partialColor[cell] ?: EMPTY_COLOR
                }
                for (dy in 0 until scale) {
                    val row = (cy * scale + dy) * w + cx * scale
                    for (dx in 0 until scale) out[row + dx] = color
                }
            }
        }
        return Thumbnail(w, h, out)
    }

    private fun opaque(argb: Int): Int = argb or 0xFF000000.toInt()
}
