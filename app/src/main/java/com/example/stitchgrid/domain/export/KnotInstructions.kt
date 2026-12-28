package com.example.stitchgrid.domain.export

/** Written steps for a knot chart: one line per row, so a bracelet can be followed without the picture. */
object KnotInstructions {
    private const val LETTERS = 26

    /** The letters above the strings: A to Z, then AA, AB ... */
    fun stringLetter(index: Int): String =
        if (index < LETTERS) ('A' + index).toString() else "${'A' + (index / LETTERS - 1)}${'A' + index % LETTERS}"

    /** The letter of string [index] by its color only: the colors get A, B, C ... in order of first appearance. */
    fun colorLetter(chart: KnotChart, index: Int): String {
        val colors = chart.stringColors.toList().distinct()
        return stringLetter(colors.indexOf(chart.stringColors[index]))
    }

    /** The arrow of a knot: forward points down to the right, backward down to the left. */
    fun arrow(kind: KnotKind): String = when (kind) {
        KnotKind.F -> "\u2198"
        KnotKind.B -> "\u2199"
        KnotKind.FB -> "\u2198\u2199"
        KnotKind.BF -> "\u2199\u2198"
    }

    /**
     * For every row, its knots from left to right as "AB ↘": the two strings in the knot (left one first,
     * as they lie before the knot) and the knot's arrow.
     */
    fun rows(chart: KnotChart): List<String> {
        val slots = IntArray(chart.strings) { it }
        val lines = Array(chart.rows) { ArrayList<String>() }
        for (k in chart.knots) {
            val left = slots[k.slot]
            val right = slots[k.slot + 1]
            lines[k.row].add("${colorLetter(chart, left)}${colorLetter(chart, right)} ${arrow(k.kind)}")
            if (k.kind.swaps) {
                slots[k.slot] = right
                slots[k.slot + 1] = left
            }
        }
        return lines.map { it.joinToString("   ") }
    }
}
