package com.example.stitchgrid.domain.editor

import com.example.stitchgrid.domain.Backstitch
import com.example.stitchgrid.domain.PartialKind
import com.example.stitchgrid.domain.PartialStitch
import kotlin.math.hypot

/**
 * Pure helpers for the half/quarter stitch list and the backstitch list. Functions that change a
 * list return the same instance when nothing changed, so callers can tell with `===`.
 */
object StitchLists {
    /** Largest distance, in cells, between a tap and a backstitch for the tap to remove it. */
    const val REMOVE_DISTANCE = 0.4

    /** The stitch at ([x], [y]) plus its mirror images for [mirror]. Mirrored kinds are flipped too. */
    fun partialVariants(
        x: Int, y: Int, kind: PartialKind, colorIndex: Int,
        gridWidth: Int, gridHeight: Int, mirror: MirrorMode,
    ): List<PartialStitch> {
        val leftRight = mirror == MirrorMode.LEFT_RIGHT || mirror == MirrorMode.BOTH
        val topBottom = mirror == MirrorMode.TOP_BOTTOM || mirror == MirrorMode.BOTH
        val out = LinkedHashSet<PartialStitch>()
        out.add(PartialStitch(x, y, kind, colorIndex))
        if (leftRight) out.add(PartialStitch(gridWidth - 1 - x, y, kind.flippedHorizontally(), colorIndex))
        if (topBottom) out.add(PartialStitch(x, gridHeight - 1 - y, kind.flippedVertically(), colorIndex))
        if (leftRight && topBottom) {
            out.add(
                PartialStitch(
                    gridWidth - 1 - x, gridHeight - 1 - y,
                    kind.flippedHorizontally().flippedVertically(), colorIndex,
                ),
            )
        }
        return out.toList()
    }

    /** Adds [stitch], replacing a stitch of the same kind in the same cell. */
    fun withPartial(list: List<PartialStitch>, stitch: PartialStitch): List<PartialStitch> {
        if (stitch in list) return list
        return list.filterNot { it.x == stitch.x && it.y == stitch.y && it.kind == stitch.kind && it.layer == stitch.layer } + stitch
    }

    fun withoutPartialsAt(list: List<PartialStitch>, x: Int, y: Int): List<PartialStitch> =
        if (list.any { it.x == x && it.y == y }) list.filterNot { it.x == x && it.y == y } else list

    /** The line from corner ([x1], [y1]) to ([x2], [y2]) plus its mirror images. Corners run 0..width and 0..height. */
    fun backstitchVariants(
        x1: Int, y1: Int, x2: Int, y2: Int, colorIndex: Int,
        gridWidth: Int, gridHeight: Int, mirror: MirrorMode,
    ): List<Backstitch> {
        val leftRight = mirror == MirrorMode.LEFT_RIGHT || mirror == MirrorMode.BOTH
        val topBottom = mirror == MirrorMode.TOP_BOTTOM || mirror == MirrorMode.BOTH
        val out = LinkedHashSet<Backstitch>()
        out.add(Backstitch(x1, y1, x2, y2, colorIndex))
        if (mirror == MirrorMode.DIAGONAL) {
            addIfInside(out, Backstitch(y1, x1, y2, x2, colorIndex), gridWidth, gridHeight)
        }
        if (mirror == MirrorMode.ROTATE) {
            val w = gridWidth
            val h = gridHeight
            addIfInside(out, Backstitch(w - y1, x1, w - y2, x2, colorIndex), w, h)
            addIfInside(out, Backstitch(w - x1, h - y1, w - x2, h - y2, colorIndex), w, h)
            addIfInside(out, Backstitch(y1, h - x1, y2, h - x2, colorIndex), w, h)
        }
        if (leftRight) out.add(Backstitch(gridWidth - x1, y1, gridWidth - x2, y2, colorIndex))
        if (topBottom) out.add(Backstitch(x1, gridHeight - y1, x2, gridHeight - y2, colorIndex))
        if (leftRight && topBottom) {
            out.add(Backstitch(gridWidth - x1, gridHeight - y1, gridWidth - x2, gridHeight - y2, colorIndex))
        }
        return out.toList()
    }

    private fun addIfInside(out: MutableSet<Backstitch>, line: Backstitch, gridWidth: Int, gridHeight: Int) {
        val inside = line.x1 in 0..gridWidth && line.x2 in 0..gridWidth &&
            line.y1 in 0..gridHeight && line.y2 in 0..gridHeight
        if (inside) out.add(line)
    }

    /** Adds [line] unless the same line (in either direction, same color) is already there. */
    fun withBackstitch(list: List<Backstitch>, line: Backstitch): List<Backstitch> =
        if (list.any { sameLine(it, line) }) list else list + line

    /** Index of the backstitch closest to the point ([fx], [fy]) (in cell units) within [maxDistance], or -1. */
    fun nearestBackstitch(list: List<Backstitch>, fx: Double, fy: Double, maxDistance: Double = REMOVE_DISTANCE): Int {
        var best = -1
        var bestDistance = maxDistance
        for ((i, b) in list.withIndex()) {
            val d = distanceToSegment(fx, fy, b.x1.toDouble(), b.y1.toDouble(), b.x2.toDouble(), b.y2.toDouble())
            if (d <= bestDistance) {
                best = i
                bestDistance = d
            }
        }
        return best
    }

    fun distanceToSegment(px: Double, py: Double, x1: Double, y1: Double, x2: Double, y2: Double): Double {
        val dx = x2 - x1
        val dy = y2 - y1
        val lengthSquared = dx * dx + dy * dy
        if (lengthSquared == 0.0) return hypot(px - x1, py - y1)
        val t = (((px - x1) * dx + (py - y1) * dy) / lengthSquared).coerceIn(0.0, 1.0)
        return hypot(px - (x1 + t * dx), py - (y1 + t * dy))
    }

    private fun sameLine(a: Backstitch, b: Backstitch): Boolean {
        if (a.colorIndex != b.colorIndex || a.layer != b.layer) return false
        val forward = a.x1 == b.x1 && a.y1 == b.y1 && a.x2 == b.x2 && a.y2 == b.y2
        val backward = a.x1 == b.x2 && a.y1 == b.y2 && a.x2 == b.x1 && a.y2 == b.y1
        return forward || backward
    }
}
