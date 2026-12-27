package com.example.stitchgrid.domain.export

import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

/**
 * The arrows of the four knots, as in the online charts, in a square of side 1 around (0, 0) with y pointing down:
 * forward points down to the right, backward down to the left; forward-backward goes down to the right and turns
 * to end pointing down to the left, backward-forward is its mirror image. Alpha charts point sideways instead.
 */
object KnotArrowShape {
    private const val HEAD = 0.16f
    private const val HEAD_ANGLE = 0.6f // about 35 degrees

    private fun path(kind: KnotKind, tilted: Boolean): List<Pair<Float, Float>> {
        val tilt = if (tilted) 0.16f else 0f
        return when (kind) {
            KnotKind.F -> listOf(-0.22f to -tilt, 0.22f to tilt)
            KnotKind.B -> listOf(0.22f to -tilt, -0.22f to tilt)
            KnotKind.FB -> listOf(-0.2f to -0.3f, 0.2f to -0.02f, -0.2f to 0.3f)
            KnotKind.BF -> listOf(0.2f to -0.3f, -0.2f to -0.02f, 0.2f to 0.3f)
        }
    }

    /** The lines of the arrow, each as x0, y0, x1, y1: the shaft in one or two legs and the two sides of the head. */
    fun lines(kind: KnotKind, tilted: Boolean): List<FloatArray> {
        val points = path(kind, tilted)
        val out = ArrayList<FloatArray>()
        for (i in 0 until points.size - 1) out.add(floatArrayOf(points[i].first, points[i].second, points[i + 1].first, points[i + 1].second))
        val (x1, y1) = points.last()
        val (x0, y0) = points[points.size - 2]
        val length = hypot(x1 - x0, y1 - y0)
        val dx = (x0 - x1) / length
        val dy = (y0 - y1) / length
        for (sign in floatArrayOf(-1f, 1f)) {
            val a = HEAD_ANGLE * sign
            val wx = dx * cos(a) - dy * sin(a)
            val wy = dx * sin(a) + dy * cos(a)
            out.add(floatArrayOf(x1, y1, x1 + wx * HEAD, y1 + wy * HEAD))
        }
        return out
    }
}
