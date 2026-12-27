package com.example.stitchgrid.domain

import com.example.stitchgrid.domain.export.KnotKind

/**
 * Knot types set by hand on a bracelet. They are stored as half and quarter stitches in the knot's cell, which a
 * bracelet otherwise does not use (the top quarters are used for edge triangles, see [BraceletTriangles]).
 */
object BraceletKinds {

    /** The color number of a knot type: it belongs to no palette color, so it never keeps a color from being removed. */
    const val NO_COLOR = -1

    private fun marker(kind: KnotKind): PartialKind = when (kind) {
        KnotKind.F -> PartialKind.HALF_SLASH
        KnotKind.B -> PartialKind.HALF_BACKSLASH
        KnotKind.FB -> PartialKind.QUARTER_BOTTOM_LEFT
        KnotKind.BF -> PartialKind.QUARTER_BOTTOM_RIGHT
    }

    /** True for a stored knot type (as opposed to a half or quarter stitch someone drew). */
    fun isKnotType(p: PartialStitch): Boolean = kindOf(p.kind) != null

    private fun kindOf(partial: PartialKind): KnotKind? = KnotKind.entries.firstOrNull { marker(it) == partial }

    private fun exists(width: Int, height: Int, x: Int, y: Int): Boolean =
        y in 0 until height && x in 0 until (if (y % 2 == 0) width else width - 1)

    /** The knot types set by hand, by cell number (row * width + column). */
    fun pins(partials: List<PartialStitch>, width: Int, height: Int): Map<Int, KnotKind> {
        val out = HashMap<Int, KnotKind>()
        for (p in partials) {
            val kind = kindOf(p.kind) ?: continue
            if (exists(width, height, p.x, p.y)) out[p.y * width + p.x] = kind
        }
        return out
    }

    /** [partials] with the knot at ([x], [y]) set to [kind], or to the solver's choice again when null. */
    fun with(partials: List<PartialStitch>, x: Int, y: Int, kind: KnotKind?, layer: Int): List<PartialStitch> {
        val rest = partials.filterNot { it.x == x && it.y == y && kindOf(it.kind) != null }
        return if (kind == null) rest else rest + PartialStitch(x, y, marker(kind), NO_COLOR, layer)
    }
}
