package com.example.stitchgrid.domain.library

import com.example.stitchgrid.domain.BraceletKinds
import com.example.stitchgrid.domain.BraceletStrip
import com.example.stitchgrid.domain.BraceletTriangles
import com.example.stitchgrid.domain.Pattern
import com.example.stitchgrid.domain.export.KnotChartBuilder
import com.example.stitchgrid.domain.export.KnotEdges
import com.example.stitchgrid.domain.export.KnotResult
import com.example.stitchgrid.domain.export.KnotStyle

/** The thumbnail of a bracelet: its finished look, the diamonds running down with the first row at the top. */
object BraceletThumbnail {

    fun render(pattern: Pattern, target: Int): Thumbnail {
        val w = pattern.width
        val rows = pattern.height
        val unit = (minOf(target / w, 2 * target / (REPEATS * rows)).coerceAtLeast(2) / 2) * 2
        val width = w * unit
        // Cut straight through the middle of the first and the last row of knots; the pattern is stacked.
        val height = (REPEATS * rows - 1) * unit / 2
        // Blank knots are transparent; for the knot chart they count as white.
        val argbOf = { v: Short -> if (v > 0 && v <= pattern.palette.size) pattern.palette[v - 1].argb or OPAQUE else WHITE }
        val whiteIsBlank = pattern.palette.none { (it.argb or OPAQUE) == WHITE }
        var edges: KnotEdges? = null
        for (style in KnotStyle.entries) {
            val result = KnotChartBuilder.build(pattern.cells, w, rows, style, emptyMap(), BraceletKinds.pins(pattern.visiblePartials, w, rows), argbOf)
            if (result is KnotResult.Ok) {
                edges = KnotEdges.of(result.chart)
                break
            }
        }
        val triangles = BraceletTriangles.colors(pattern.visiblePartials, w, pattern.palette.map { it.argb or OPAQUE })
        val out = IntArray(width * height)
        for (py in 0 until height) {
            for (px in 0 until width) {
                val sx = (px + 0.5f) / unit
                val total = 0.5f + (py + 0.5f) / unit
                var knot: Pair<Int, Int>? = null
                var edge: Pair<Int, Boolean>? = null
                var sy = total
                for (stack in 0 until REPEATS) {
                    sy = total - stack * rows * 0.5f
                    knot = BraceletStrip.knotAt(sx, sy, w, rows)
                    if (knot != null) break
                    edge = BraceletStrip.edgeAt(sx, sy, w, rows)
                    if (edge != null) break
                }
                if (knot != null) {
                    val v = pattern.cells[knot.second * w + knot.first]
                    if (v > 0) out[py * width + px] = argbOf(v)
                    continue
                }
                if (edge == null) continue
                val own = triangles[BraceletTriangles.key(edge.first, edge.second)]
                if (own != null) {
                    out[py * width + px] = own
                    continue
                }
                val color = edges?.let { if (edge.second) it.right[edge.first] else it.left[edge.first] }
                if (color != null && !(whiteIsBlank && color == WHITE)) out[py * width + px] = color
            }
        }
        return Thumbnail(width, height, out)
    }

    /** How many times the pattern is stacked. */
    private const val REPEATS = 2
    private const val OPAQUE = 0xFF000000.toInt()
    private const val WHITE = 0xFFFFFFFF.toInt()
}
