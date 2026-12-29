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
        val period = BraceletStrip.period(pattern.cells, w, rows)
        val rowsTotal = (REPEATS - 1) * period + rows
        val unit = (minOf(target / w, 2 * target / rowsTotal).coerceAtLeast(2) / 2) * 2
        val width = w * unit
        // Cut straight through the middle of the first and the last row of knots; the pattern is stacked.
        val height = (rowsTotal - 1) * unit / 2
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

        /** The color at ([sx], [sy]) in knot units, or 0 where there is nothing. */
        fun colorAt(sx: Float, total: Float): Int {
            var knot: Pair<Int, Int>? = null
            var edge: Pair<Int, Boolean>? = null
            for (stack in 0 until REPEATS) {
                val sy = total - stack * period * 0.5f
                knot = BraceletStrip.knotAt(sx, sy, w, rows)
                if (knot != null) break
                edge = BraceletStrip.edgeAt(sx, sy, w, rows)
                if (edge != null) break
            }
            if (knot != null) {
                val v = pattern.cells[knot.second * w + knot.first]
                return if (v > 0) argbOf(v) else 0
            }
            if (edge == null) return 0
            val own = triangles[BraceletTriangles.key(edge.first, edge.second)]
            if (own != null) return own
            val color = edges?.let { if (edge.second) it.right[edge.first] else it.left[edge.first] }
            return if (color != null && !(whiteIsBlank && color == WHITE)) color else 0
        }

        // Every pixel is the average of a few samples, so the slanted edges of the diamonds are smooth.
        for (py in 0 until height) {
            for (px in 0 until width) {
                var alpha = 0
                var red = 0
                var green = 0
                var blue = 0
                for (j in 0 until SAMPLES) {
                    for (i in 0 until SAMPLES) {
                        val c = colorAt((px + (i + 0.5f) / SAMPLES) / unit, 0.5f + (py + (j + 0.5f) / SAMPLES) / unit)
                        if (c == 0) continue
                        alpha++
                        red += (c shr 16) and 0xFF
                        green += (c shr 8) and 0xFF
                        blue += c and 0xFF
                    }
                }
                if (alpha == 0) continue
                val a = alpha * 255 / (SAMPLES * SAMPLES)
                out[py * width + px] = (a shl 24) or ((red / alpha) shl 16) or ((green / alpha) shl 8) or (blue / alpha)
            }
        }
        return Thumbnail(width, height, out)
    }

    /** How many times the pattern is stacked. */
    private const val REPEATS = 2
    private const val SAMPLES = 3
    private const val OPAQUE = 0xFF000000.toInt()
    private const val WHITE = 0xFFFFFFFF.toInt()
}
