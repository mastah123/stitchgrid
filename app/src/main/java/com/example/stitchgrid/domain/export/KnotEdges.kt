package com.example.stitchgrid.domain.export

/**
 * The colors of the two outer strings in every row. In rows that start one slot in, these strings are not tied,
 * so they show at the two edges of the finished bracelet as half knots.
 */
class KnotEdges(val left: IntArray, val right: IntArray) {
    companion object {
        fun of(chart: KnotChart): KnotEdges {
            val left = IntArray(chart.rows)
            val right = IntArray(chart.rows)
            val slots = IntArray(chart.strings) { it }
            val byRow = chart.knots.groupBy { it.row }
            for (row in 0 until chart.rows) {
                left[row] = chart.stringColors[slots[0]]
                right[row] = chart.stringColors[slots[chart.strings - 1]]
                for (k in byRow[row].orEmpty()) {
                    if (!k.kind.swaps) continue
                    val a = slots[k.slot]
                    slots[k.slot] = slots[k.slot + 1]
                    slots[k.slot + 1] = a
                }
            }
            return KnotEdges(left, right)
        }
    }
}
