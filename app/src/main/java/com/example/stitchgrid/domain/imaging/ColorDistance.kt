package com.example.stitchgrid.domain.imaging

import kotlin.math.cbrt
import kotlin.math.pow
import kotlin.math.sqrt

/** A color in CIE L*a*b*, where distance roughly matches how different two colors look. */
class Lab(val l: Double, val a: Double, val b: Double)

object ColorDistance {
    private const val WHITE_X = 0.95047
    private const val WHITE_Z = 1.08883

    fun toLab(argb: Int): Lab {
        val r = linear((argb shr 16) and 0xFF)
        val g = linear((argb shr 8) and 0xFF)
        val b = linear(argb and 0xFF)
        val x = (0.4124564 * r + 0.3575761 * g + 0.1804375 * b) / WHITE_X
        val y = 0.2126729 * r + 0.7151522 * g + 0.0721750 * b
        val z = (0.0193339 * r + 0.1191920 * g + 0.9503041 * b) / WHITE_Z
        val fx = f(x)
        val fy = f(y)
        val fz = f(z)
        return Lab(116 * fy - 16, 500 * (fx - fy), 200 * (fy - fz))
    }

    fun distance(p: Lab, q: Lab): Double = sqrt(squared(p, q))

    fun squared(p: Lab, q: Lab): Double {
        val dl = p.l - q.l
        val da = p.a - q.a
        val db = p.b - q.b
        return dl * dl + da * da + db * db
    }

    /** Index in [palette] of the color closest to [color], or -1 when the palette is empty. */
    fun nearestIndex(color: Lab, palette: List<Lab>): Int {
        var best = -1
        var bestDistance = Double.MAX_VALUE
        for (i in palette.indices) {
            val d = squared(color, palette[i])
            if (d < bestDistance) {
                bestDistance = d
                best = i
            }
        }
        return best
    }

    private fun linear(channel: Int): Double {
        val c = channel / 255.0
        return if (c <= 0.04045) c / 12.92 else ((c + 0.055) / 1.055).pow(2.4)
    }

    private fun f(t: Double): Double = if (t > 0.008856) cbrt(t) else 7.787 * t + 16.0 / 116.0
}
