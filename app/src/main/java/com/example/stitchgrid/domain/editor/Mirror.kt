package com.example.stitchgrid.domain.editor

object Mirror {
    const val MAX_TILES = 4

    /**
     * [points] plus their mirror images for [mode], then repeated [tiles] times across and down
     * (tile size is the grid size divided by [tiles]). No duplicates. Points may fall outside the
     * grid, for example a diagonal mirror of a non-square grid; callers skip those.
     */
    fun expand(points: List<GridPoint>, width: Int, height: Int, mode: MirrorMode, tiles: Int = 1): List<GridPoint> {
        val mirrored = if (mode == MirrorMode.NONE) points else mirror(points, width, height, mode)
        return if (tiles <= 1) mirrored else tile(mirrored, width, height, tiles)
    }

    private fun mirror(points: List<GridPoint>, width: Int, height: Int, mode: MirrorMode): List<GridPoint> {
        val out = LinkedHashSet<GridPoint>()
        for (p in points) {
            out.add(p)
            when (mode) {
                MirrorMode.LEFT_RIGHT -> out.add(GridPoint(width - 1 - p.x, p.y))
                MirrorMode.TOP_BOTTOM -> out.add(GridPoint(p.x, height - 1 - p.y))
                MirrorMode.BOTH -> {
                    out.add(GridPoint(width - 1 - p.x, p.y))
                    out.add(GridPoint(p.x, height - 1 - p.y))
                    out.add(GridPoint(width - 1 - p.x, height - 1 - p.y))
                }
                MirrorMode.DIAGONAL -> out.add(GridPoint(p.y, p.x))
                MirrorMode.ROTATE -> {
                    // Quarter turns about the centre; needs a square grid to stay inside it.
                    out.add(GridPoint(width - 1 - p.y, p.x))
                    out.add(GridPoint(width - 1 - p.x, height - 1 - p.y))
                    out.add(GridPoint(p.y, height - 1 - p.x))
                }
                MirrorMode.NONE -> Unit
            }
        }
        return out.toList()
    }

    private fun tile(points: List<GridPoint>, width: Int, height: Int, tiles: Int): List<GridPoint> {
        val stepX = width / tiles
        val stepY = height / tiles
        if (stepX < 1 || stepY < 1) return points
        val out = LinkedHashSet<GridPoint>()
        for (p in points) {
            // The tile grid is anchored at the top-left, so move the point into tile (0, 0)
            // first and copy it from there.
            val baseX = p.x - Math.floorDiv(p.x, stepX) * stepX
            val baseY = p.y - Math.floorDiv(p.y, stepY) * stepY
            var y = baseY
            while (y < height) {
                var x = baseX
                while (x < width) {
                    out.add(GridPoint(x, y))
                    x += stepX
                }
                y += stepY
            }
            out.add(p)
        }
        return out.toList()
    }
}
