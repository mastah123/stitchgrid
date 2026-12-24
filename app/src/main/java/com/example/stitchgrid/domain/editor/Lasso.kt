package com.example.stitchgrid.domain.editor

/** Turns a loop drawn over the grid into the cells it encloses. */
object Lasso {
    /**
     * One entry per cell of a [width] x [height] grid: true for the cells on the path and the cells whose
     * center lies inside the loop (the last point joins back to the first).
     */
    fun fill(path: List<GridPoint>, width: Int, height: Int): BooleanArray {
        val out = BooleanArray(width * height)
        for (p in path) if (p.x in 0 until width && p.y in 0 until height) out[p.y * width + p.x] = true
        if (path.size < 3) return out
        val minX = path.minOf { it.x }.coerceAtLeast(0)
        val maxX = path.maxOf { it.x }.coerceAtMost(width - 1)
        val minY = path.minOf { it.y }.coerceAtLeast(0)
        val maxY = path.maxOf { it.y }.coerceAtMost(height - 1)
        for (y in minY..maxY) {
            val cy = y + 0.5f
            for (x in minX..maxX) {
                if (inside(path, x + 0.5f, cy)) out[y * width + x] = true
            }
        }
        return out
    }

    /** Only the cells on the path, with the gaps between fast finger moves filled in. */
    fun line(path: List<GridPoint>, width: Int, height: Int): BooleanArray {
        val out = BooleanArray(width * height)
        fun mark(x: Int, y: Int) {
            if (x in 0 until width && y in 0 until height) out[y * width + x] = true
        }
        for (i in path.indices) {
            val a = path[i]
            mark(a.x, a.y)
            if (i == 0) continue
            val b = path[i - 1]
            val steps = maxOf(kotlin.math.abs(a.x - b.x), kotlin.math.abs(a.y - b.y))
            for (s in 1 until steps) {
                mark(b.x + Math.round((a.x - b.x) * s / steps.toFloat()), b.y + Math.round((a.y - b.y) * s / steps.toFloat()))
            }
        }
        return out
    }

    /** Even-odd test of the point ([px], [py]) against the loop through the centers of the path cells. */
    private fun inside(path: List<GridPoint>, px: Float, py: Float): Boolean {
        var inside = false
        var j = path.size - 1
        for (i in path.indices) {
            val ay = path[i].y + 0.5f
            val by = path[j].y + 0.5f
            if ((ay > py) != (by > py)) {
                val ax = path[i].x + 0.5f
                val bx = path[j].x + 0.5f
                if (px < (bx - ax) * (py - ay) / (by - ay) + ax) inside = !inside
            }
            j = i
        }
        return inside
    }
}
