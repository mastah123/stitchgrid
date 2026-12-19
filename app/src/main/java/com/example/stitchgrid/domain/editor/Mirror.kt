package com.example.stitchgrid.domain.editor

object Mirror {

    /** [points] plus their mirror images for [mode], without duplicates. */
    fun expand(points: List<GridPoint>, width: Int, height: Int, mode: MirrorMode): List<GridPoint> {
        if (mode == MirrorMode.NONE) return points
        val out = LinkedHashSet<GridPoint>()
        for (p in points) {
            out.add(p)
            if (mode != MirrorMode.TOP_BOTTOM) out.add(GridPoint(width - 1 - p.x, p.y))
            if (mode != MirrorMode.LEFT_RIGHT) out.add(GridPoint(p.x, height - 1 - p.y))
            if (mode == MirrorMode.BOTH) out.add(GridPoint(width - 1 - p.x, height - 1 - p.y))
        }
        return out.toList()
    }
}
