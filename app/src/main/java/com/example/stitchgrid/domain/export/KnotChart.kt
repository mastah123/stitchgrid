package com.example.stitchgrid.domain.export

/**
 * A friendship-bracelet chart for a two-color drawing: the color of every string at the start and, for
 * every knot, the color it shows and whether it is a forward (→) or a backward (←) knot.
 *
 * Rows are knotted from the top. An even row (counting from 0) pairs strings (0,1), (2,3) ...; an odd row
 * pairs (1,2), (3,4) ... and leaves the two edge strings alone. Every knot swaps its two strings.
 */
class KnotChart(
    val strings: Int,
    val rows: Int,
    /** The color of each string, left to right, before the first row. */
    val stringColors: IntArray,
    val knots: List<Knot>,
) {
    /** The knot in [row] that joins the strings in slots [slot] and [slot] + 1. */
    class Knot(val row: Int, val slot: Int, val argb: Int, val forward: Boolean)
}

/** Why a drawing cannot be turned into a knot chart. */
sealed interface KnotProblem {
    data object Empty : KnotProblem
    data object TooBig : KnotProblem
    data class TooManyColors(val count: Int) : KnotProblem
    data object CannotBeKnotted : KnotProblem
}

sealed interface KnotResult {
    class Ok(val chart: KnotChart) : KnotResult
    class Failed(val problem: KnotProblem) : KnotResult
}

object KnotChartBuilder {
    const val MAX_WIDTH = 20
    const val MAX_ROWS = 150

    /**
     * Builds the chart for a drawing [width] x [height] whose cells hold 0 (empty) or a palette number from 1;
     * [argbOf] gives the color shown for a cell value. In every second row the last column is not used,
     * because those rows have one knot fewer.
     */
    fun build(cells: ShortArray, width: Int, height: Int, argbOf: (Short) -> Int): KnotResult {
        if (width < 1 || height < 1 || cells.all { it == 0.toShort() }) return KnotResult.Failed(KnotProblem.Empty)
        if (width > MAX_WIDTH || height > MAX_ROWS) return KnotResult.Failed(KnotProblem.TooBig)
        val strings = 2 * width

        val knotSlots = ArrayList<IntArray>() // row, slot, wanted color
        val colors = ArrayList<Int>()
        for (y in 0 until height) {
            val count = if (y % 2 == 0) width else width - 1
            for (k in 0 until count) {
                val argb = argbOf(cells[y * width + k])
                if (argb !in colors) colors.add(argb)
                knotSlots.add(intArrayOf(y, 2 * k + y % 2, colors.indexOf(argb)))
            }
        }
        if (colors.size > 2) return KnotResult.Failed(KnotProblem.TooManyColors(colors.size))

        // Both knot kinds swap their two strings, so the strings follow fixed paths and each knot joins a known pair.
        val slots = IntArray(strings) { it }
        val left = IntArray(knotSlots.size)
        val right = IntArray(knotSlots.size)
        for ((i, knot) in knotSlots.withIndex()) {
            val p = knot[1]
            left[i] = slots[p]
            right[i] = slots[p + 1]
            slots[p] = right[i].also { slots[p + 1] = left[i] }
        }

        val second = colors.size == 2
        val onSecond = if (second) solve(strings, knotSlots, left, right) ?: return KnotResult.Failed(KnotProblem.CannotBeKnotted)
        else BooleanArray(strings)
        fun colorIndexOf(string: Int) = if (onSecond[string]) 1 else 0

        val knots = knotSlots.mapIndexed { i, knot ->
            val forward = colorIndexOf(left[i]) == knot[2]
            Knot(knot[0], knot[1], colors[knot[2]], forward)
        }
        return KnotResult.Ok(KnotChart(strings, height, IntArray(strings) { colors[colorIndexOf(it)] }, knots))
    }

    private fun Knot(row: Int, slot: Int, argb: Int, forward: Boolean) = KnotChart.Knot(row, slot, argb, forward)

    /**
     * Chooses a color for every string so each knot can show its wanted color: the knot shows one of its two
     * strings, so for a wanted second color at least one of them must have it, otherwise at least one must not.
     * That is a 2-satisfiability problem. Returns null when no choice works.
     */
    private fun solve(strings: Int, knots: List<IntArray>, left: IntArray, right: IntArray): BooleanArray? {
        // Node 2s means "string s has the second color", node 2s + 1 means "it has the first".
        val edges = Array(2 * strings) { ArrayList<Int>() }
        for ((i, knot) in knots.withIndex()) {
            val a = left[i]
            val b = right[i]
            if (knot[2] == 1) {
                edges[2 * a + 1].add(2 * b)
                edges[2 * b + 1].add(2 * a)
            } else {
                edges[2 * a].add(2 * b + 1)
                edges[2 * b].add(2 * a + 1)
            }
        }
        val component = components(edges)
        val result = BooleanArray(strings)
        for (s in 0 until strings) {
            if (component[2 * s] == component[2 * s + 1]) return null
            result[s] = component[2 * s] < component[2 * s + 1]
        }
        return result
    }

    /** Strongly connected components (Tarjan); components are numbered in the order they are completed. */
    private fun components(edges: Array<ArrayList<Int>>): IntArray {
        val n = edges.size
        val index = IntArray(n) { -1 }
        val low = IntArray(n)
        val onStack = BooleanArray(n)
        val component = IntArray(n) { -1 }
        val stack = ArrayList<Int>()
        var counter = 0
        var components = 0

        fun visit(v: Int) {
            index[v] = counter
            low[v] = counter
            counter++
            stack.add(v)
            onStack[v] = true
            for (w in edges[v]) {
                if (index[w] < 0) {
                    visit(w)
                    low[v] = minOf(low[v], low[w])
                } else if (onStack[w]) {
                    low[v] = minOf(low[v], index[w])
                }
            }
            if (low[v] == index[v]) {
                while (true) {
                    val w = stack.removeAt(stack.size - 1)
                    onStack[w] = false
                    component[w] = components
                    if (w == v) break
                }
                components++
            }
        }
        for (v in 0 until n) if (index[v] < 0) visit(v)
        return component
    }
}
