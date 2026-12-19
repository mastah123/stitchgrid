package com.example.stitchgrid.domain.editor

/** Square brush sizes for the pencil and the eraser (1x1, 2x2 or 3x3 cells). */
object Brush {
    const val MIN_SIZE = 1
    const val MAX_SIZE = 3

    fun clamp(size: Int): Int = size.coerceIn(MIN_SIZE, MAX_SIZE)

    /**
     * Every cell covered when a brush of [size] is put on each of [points]. The brush is centered
     * on the point; an even size reaches one cell more to the right and down. Cells may lie
     * outside the grid, the caller skips those.
     */
    fun expand(points: List<GridPoint>, size: Int): List<GridPoint> {
        val n = clamp(size)
        if (n == 1) return points
        val before = (n - 1) / 2
        val covered = LinkedHashSet<GridPoint>()
        for (p in points) {
            for (dy in 0 until n) {
                for (dx in 0 until n) covered.add(GridPoint(p.x - before + dx, p.y - before + dy))
            }
        }
        return covered.toList()
    }
}
