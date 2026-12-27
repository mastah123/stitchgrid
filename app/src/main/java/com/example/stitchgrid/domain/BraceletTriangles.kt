package com.example.stitchgrid.domain

/**
 * Colors of single edge triangles of a bracelet's finished look. They are stored as quarter stitches, which a
 * bracelet otherwise does not use: the left triangle of an odd row as a top-left quarter in column 0, the right
 * one as a top-right quarter in the last column. A triangle without one shows the color of its outer string.
 */
object BraceletTriangles {

    private fun kind(right: Boolean) = if (right) PartialKind.QUARTER_TOP_RIGHT else PartialKind.QUARTER_TOP_LEFT

    /** The key of the triangle of [row] on the right or the left, as used by [colors]. */
    fun key(row: Int, right: Boolean): Int = row * 2 + (if (right) 1 else 0)

    private fun isTriangle(p: PartialStitch, width: Int): Boolean =
        p.y % 2 == 1 && ((p.kind == kind(false) && p.x == 0) || (p.kind == kind(true) && p.x == width - 1))

    /** The color (as palette argb) of every triangle that has its own color, by [key]. */
    fun colors(partials: List<PartialStitch>, width: Int, palette: List<Int>): Map<Int, Int> {
        val out = HashMap<Int, Int>()
        for (p in partials) {
            if (!isTriangle(p, width) || p.colorIndex !in palette.indices) continue
            out[key(p.y, p.kind == kind(true))] = palette[p.colorIndex]
        }
        return out
    }

    /** [partials] with the triangle of [row] set to palette color [colorIndex], or back to its string's color when null. */
    fun with(partials: List<PartialStitch>, width: Int, row: Int, right: Boolean, colorIndex: Int?, layer: Int): List<PartialStitch> {
        val rest = partials.filterNot { isTriangle(it, width) && it.y == row && it.kind == kind(right) }
        if (colorIndex == null) return rest
        return rest + PartialStitch(if (right) width - 1 else 0, row, kind(right), colorIndex, layer)
    }
}
