package com.example.stitchgrid.domain.library

import com.example.stitchgrid.domain.BraceletStrip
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
        val unit = (minOf(target / w, 2 * target / (rows + 1)).coerceAtLeast(2) / 2) * 2
        val width = w * unit
        val height = (rows + 1) * unit / 2
        val empty = ThumbnailPixels.EMPTY_COLOR
        val argbOf = { v: Short -> if (v > 0 && v <= pattern.palette.size) pattern.palette[v - 1].argb or OPAQUE else empty }
        var edges: KnotEdges? = null
        for (style in KnotStyle.entries) {
            val result = KnotChartBuilder.build(pattern.cells, w, rows, style, argbOf)
            if (result is KnotResult.Ok) {
                edges = KnotEdges.of(result.chart)
                break
            }
        }
        val out = IntArray(width * height)
        for (py in 0 until height) {
            for (px in 0 until width) {
                val sx = (px + 0.5f) / unit
                val sy = (py + 0.5f) / unit
                val knot = BraceletStrip.knotAt(sx, sy, w, rows)
                if (knot != null) {
                    out[py * width + px] = argbOf(pattern.cells[knot.second * w + knot.first])
                    continue
                }
                val edge = BraceletStrip.edgeAt(sx, sy, w, rows) ?: continue
                val color = edges?.let { if (edge.second) it.right[edge.first] else it.left[edge.first] }
                out[py * width + px] = color ?: empty
            }
        }
        return Thumbnail(width, height, out)
    }

    private const val OPAQUE = 0xFF000000.toInt()
}
