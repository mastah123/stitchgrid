package com.example.stitchgrid.domain.export

/** The two kinds of knot chart: Alpha uses only forward and backward knots, Normal also the two that keep the strings in place. */
enum class KnotStyle { ALPHA, NORMAL }

/**
 * The four knots. A forward knot (→) shows the left string's color and swaps the two strings; a backward knot
 * (←) shows the right string's color and swaps them. Forward-backward and backward-forward knots show the left and
 * the right string's color and leave the strings where they are.
 */
enum class KnotKind(val swaps: Boolean, val showsLeft: Boolean) {
    F(true, true),
    B(true, false),
    FB(false, true),
    BF(false, false),
}

/**
 * A friendship-bracelet chart: the color of every string at the start and, for every knot, the color it shows
 * and its kind.
 *
 * Rows are knotted from the top. An even row (counting from 0) pairs strings (0,1), (2,3) ...; an odd row
 * pairs (1,2), (3,4) ... and leaves the two edge strings alone.
 */
class KnotChart(
    val strings: Int,
    val rows: Int,
    val style: KnotStyle,
    /** The color of each string, left to right, before the first row. */
    val stringColors: IntArray,
    val knots: List<Knot>,
) {
    /**
     * The color every knot (in the order of [knots]) shows when the strings start with [colors] and the knots
     * are tied as they are in this chart.
     */
    fun shownWith(colors: IntArray, kindAt: (Int) -> KnotKind = { knots[it].kind }): IntArray {
        val slots = IntArray(strings) { it }
        return IntArray(knots.size) { i ->
            val k = knots[i]
            val kind = kindAt(i)
            val left = slots[k.slot]
            val right = slots[k.slot + 1]
            if (kind.swaps) {
                slots[k.slot] = right
                slots[k.slot + 1] = left
            }
            if (kind.showsLeft) colors[left] else colors[right]
        }
    }

    /** The knot in [row] that joins the strings in slots [slot] and [slot] + 1. */
    class Knot(val row: Int, val slot: Int, val argb: Int, val kind: KnotKind)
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
    const val MAX_COLORS = 12

    /** How many steps the searches may take before they give up. */
    private const val BUDGET = 100_000

    /**
     * Builds the chart for a drawing [width] x [height] whose cells hold 0 (empty) or a palette number from 1;
     * [argbOf] gives the color shown for a cell value. Every knot shows one cell: the strings are twice the width,
     * and in every second row the last column is not used, because those rows have one knot fewer.
     * [pins] fixes the starting color (as shown by [argbOf]) of some strings, by string number from 0; a pin may
     * be a color the drawing does not use.
     */
    fun build(cells: ShortArray, width: Int, height: Int, style: KnotStyle, argbOf: (Short) -> Int): KnotResult =
        build(cells, width, height, style, emptyMap(), argbOf)

    /** As above, with the starting colors of some strings fixed. */
    fun build(
        cells: ShortArray,
        width: Int,
        height: Int,
        style: KnotStyle,
        pins: Map<Int, Int>,
        argbOf: (Short) -> Int,
    ): KnotResult = build(cells, width, height, style, pins, emptyMap(), argbOf)

    /** A chart of a drawing without any color yet: every string and knot in [argb], so that a new bracelet can be shown. */
    fun blank(width: Int, height: Int, argb: Int): KnotChart? {
        if (width < 1 || height < 1 || width > MAX_WIDTH || height > MAX_ROWS) return null
        val knots = ArrayList<KnotChart.Knot>()
        for (row in 0 until height) {
            val count = if (row % 2 == 0) width else width - 1
            for (x in 0 until count) knots.add(KnotChart.Knot(row, 2 * x + row % 2, argb, KnotKind.F))
        }
        return KnotChart(2 * width, height, KnotStyle.ALPHA, IntArray(2 * width) { argb }, knots)
    }

    /**
     * As above, with the type of some knots set by hand: [kindPins] gives it by cell number (row * width + column).
     * Only the normal style can do that, so the alpha style fails when there are any.
     */
    fun build(
        cells: ShortArray,
        width: Int,
        height: Int,
        style: KnotStyle,
        pins: Map<Int, Int>,
        kindPins: Map<Int, KnotKind>,
        argbOf: (Short) -> Int,
    ): KnotResult {
        // The same drawing is charted by the editor, the tracker, the thumbnail and the export: do the search once.
        val key = BuildKey(IntArray(cells.size) { argbOf(cells[it]) }, width, height, style, pins, kindPins)
        synchronized(memo) { memo[key] }?.let { return it }
        val result = buildFresh(cells, width, height, style, pins, kindPins, argbOf)
        synchronized(memo) { memo[key] = result }
        return result
    }

    private class BuildKey(
        val argb: IntArray,
        val width: Int,
        val height: Int,
        val style: KnotStyle,
        val pins: Map<Int, Int>,
        val kindPins: Map<Int, KnotKind>,
    ) {
        override fun hashCode() = ((argb.contentHashCode() * 31 + width) * 31 + height) * 31 + style.hashCode() + pins.hashCode() * 7 + kindPins.hashCode() * 13
        override fun equals(other: Any?) = other is BuildKey && width == other.width && height == other.height && style == other.style &&
            pins == other.pins && kindPins == other.kindPins && argb.contentEquals(other.argb)
    }

    /** The latest results, failures included, so a chart that cannot be knotted is not searched for again. */
    private val memo = object : java.util.LinkedHashMap<BuildKey, KnotResult>(16, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<BuildKey, KnotResult>?) = size > MEMO_SIZE
    }
    private const val MEMO_SIZE = 12

    private fun buildFresh(
        cells: ShortArray,
        width: Int,
        height: Int,
        style: KnotStyle,
        pins: Map<Int, Int>,
        kindPins: Map<Int, KnotKind>,
        argbOf: (Short) -> Int,
    ): KnotResult {
        if (width < 1 || height < 1 || cells.all { it == 0.toShort() }) return KnotResult.Failed(KnotProblem.Empty)
        if (width > MAX_WIDTH || height > MAX_ROWS) return KnotResult.Failed(KnotProblem.TooBig)
        val strings = 2 * width

        val rowOf = ArrayList<Int>()
        val slotOf = ArrayList<Int>()
        val wanted = ArrayList<Int>()
        val fixed = ArrayList<KnotKind?>()
        val colors = ArrayList<Int>()
        for (y in 0 until height) {
            val count = if (y % 2 == 0) width else width - 1
            for (k in 0 until count) {
                val argb = argbOf(cells[y * width + k])
                if (argb !in colors) colors.add(argb)
                rowOf.add(y)
                slotOf.add(2 * k + y % 2)
                wanted.add(colors.indexOf(argb))
                fixed.add(kindPins[y * width + k])
            }
        }
        if (colors.size > MAX_COLORS) return KnotResult.Failed(KnotProblem.TooManyColors(colors.size))
        val drawColors = colors.size

        val pinned = IntArray(strings) { -1 }
        // A string may start with a color the drawing does not use: it is added after the drawing's colors.
        for ((string, argb) in pins) {
            if (string !in 0 until strings) continue
            if (argb !in colors) colors.add(argb)
            pinned[string] = colors.indexOf(argb)
        }

        val kinds: Array<KnotKind>
        val start: IntArray
        if (style == KnotStyle.ALPHA) {
            if (fixed.any { it != null }) return KnotResult.Failed(KnotProblem.CannotBeKnotted)
            val found = alpha(strings, slotOf, wanted, drawColors, pinned) ?: return KnotResult.Failed(KnotProblem.CannotBeKnotted)
            kinds = found.first
            start = found.second
        } else {
            val found = normal(strings, rowOf, slotOf, wanted, pinned, fixed) ?: return KnotResult.Failed(KnotProblem.CannotBeKnotted)
            kinds = found.first
            start = found.second
        }
        val knots = wanted.indices.map { KnotChart.Knot(rowOf[it], slotOf[it], colors[wanted[it]], kinds[it]) }
        return KnotResult.Ok(KnotChart(strings, height, style, IntArray(strings) { colors[start[it]] }, knots))
    }

    // ---- Alpha: every knot swaps, so the strings follow fixed paths and only their colors are free. ----

    private fun alpha(strings: Int, slotOf: List<Int>, wanted: List<Int>, colorCount: Int, pinned: IntArray): Pair<Array<KnotKind>, IntArray>? {
        val n = slotOf.size
        val slots = IntArray(strings) { it }
        val left = IntArray(n)
        val right = IntArray(n)
        for (i in 0 until n) {
            val p = slotOf[i]
            left[i] = slots[p]
            right[i] = slots[p + 1]
            slots[p] = right[i].also { slots[p + 1] = left[i] }
        }
        val color = when {
            colorCount <= 1 && pinned.all { it <= 0 } -> IntArray(strings)
            colorCount == 2 && pinned.all { it <= 1 } -> twoColors(strings, wanted, left, right, pinned) ?: return null
            else -> searchColors(strings, wanted, left, right, pinned) ?: return null
        }
        val kinds = Array(n) { if (color[left[it]] == wanted[it]) KnotKind.F else KnotKind.B }
        return kinds to color
    }

    /**
     * Two colors: the knot shows one of its two strings, so for the second color at least one of them must have it,
     * otherwise at least one must not. That is a 2-satisfiability problem, solved exactly.
     */
    private fun twoColors(strings: Int, wanted: List<Int>, left: IntArray, right: IntArray, pinned: IntArray): IntArray? {
        // Node 2s means "string s has the second color", node 2s + 1 means "it has the first".
        val edges = Array(2 * strings) { ArrayList<Int>() }
        for (i in wanted.indices) {
            val a = left[i]
            val b = right[i]
            if (wanted[i] == 1) {
                edges[2 * a + 1].add(2 * b)
                edges[2 * b + 1].add(2 * a)
            } else {
                edges[2 * a].add(2 * b + 1)
                edges[2 * b].add(2 * a + 1)
            }
        }
        for (s in 0 until strings) {
            if (pinned[s] == 1) edges[2 * s + 1].add(2 * s) else if (pinned[s] == 0) edges[2 * s].add(2 * s + 1)
        }
        val component = components(edges)
        val result = IntArray(strings)
        for (s in 0 until strings) {
            if (component[2 * s] == component[2 * s + 1]) return null
            result[s] = if (component[2 * s] < component[2 * s + 1]) 1 else 0
        }
        return result
    }

    /** More colors: a search that gives every string a color so each knot has its wanted color on one of its strings. */
    private fun searchColors(strings: Int, wanted: List<Int>, left: IntArray, right: IntArray, pinned: IntArray): IntArray? {
        val color = pinned.copyOf()
        var nodes = 0

        fun dfs(): Boolean {
            if (++nodes > BUDGET) return false
            val trail = ArrayList<Int>()
            fun undo() {
                for (t in trail) color[t] = -1
            }
            var changed = true
            while (changed) {
                changed = false
                for (i in wanted.indices) {
                    val a = left[i]
                    val b = right[i]
                    val d = wanted[i]
                    if (color[a] == d || color[b] == d) continue
                    if (color[a] >= 0 && color[b] >= 0) {
                        undo()
                        return false
                    }
                    if (color[a] >= 0) {
                        color[b] = d
                        trail.add(b)
                        changed = true
                    } else if (color[b] >= 0) {
                        color[a] = d
                        trail.add(a)
                        changed = true
                    }
                }
            }
            val open = wanted.indices.firstOrNull { color[left[it]] != wanted[it] && color[right[it]] != wanted[it] }
            if (open == null) return true
            for (choice in intArrayOf(left[open], right[open])) {
                color[choice] = wanted[open]
                if (dfs()) return true
                color[choice] = -1
            }
            undo()
            return false
        }

        if (!dfs()) return null
        return IntArray(strings) { maxOf(color[it], 0) }
    }

    // ---- Normal: knots may also leave the strings in place, so a search decides each knot in turn. ----

    /** How many steps the first, depth-first try may take. */
    private const val ATTEMPT_BUDGET = 3_000

    /** The outcome of one start of the search: found, proven impossible, or out of steps. */
    private class Attempt(val kinds: Array<KnotKind>?, val start: IntArray?, val impossible: Boolean)

    /**
     * Every knot needs one of its two strings in its color; a string that has no color yet takes it. After the knot,
     * the two strings may lie in either order, and that is the only real choice. A depth-first try (which checks the
     * knots of the next row beside each knot at once) settles easy charts and proves impossible ones; bigger charts
     * go on with a [beam] search.
     */
    private fun normal(
        strings: Int,
        rowOf: List<Int>,
        slotOf: List<Int>,
        wanted: List<Int>,
        pinned: IntArray,
        fixed: List<KnotKind?>,
    ): Pair<Array<KnotKind>, IntArray>? {
        // A quick depth-first try settles the easy charts and proves the impossible ones.
        val first = normalAttempt(strings, rowOf, slotOf, wanted, pinned, fixed, null)
        if (first.kinds != null && first.start != null) return first.kinds to first.start
        if (first.impossible) return null
        // Big charts: keep the best few thousand states row after row, instead of getting lost in one long search.
        for (cap in BEAM_CAPS) {
            val found = beam(strings, slotOf, wanted, pinned, fixed, cap)
            if (found.kinds != null && found.start != null) return found.kinds to found.start
            if (!found.truncated) return null // every state was kept, so there is no chart
        }
        return null
    }

    private val BEAM_CAPS = intArrayOf(2_000, 10_000, 40_000)

    private class Beam(val kinds: Array<KnotKind>?, val start: IntArray?, val truncated: Boolean)

    private class StateKey(val colors: IntArray) {
        override fun hashCode() = colors.contentHashCode()
        override fun equals(other: Any?) = other is StateKey && colors.contentEquals(other.colors)
    }

    private class State(val colors: IntArray, val ids: IntArray, val parent: Int, val code: Int)

    /**
     * Knot by knot, keeps every different way the strings can lie (their colors by place; a string without a color
     * is a free place that can still become anything), at most [cap] of them. Each knot needs the shown color on
     * one of its strings; after the knot the two strings may lie in either order. When no state had to be dropped,
     * an empty result proves that there is no chart.
     */
    private fun beam(
        strings: Int,
        slotOf: List<Int>,
        wanted: List<Int>,
        pinned: IntArray,
        fixed: List<KnotKind?>,
        cap: Int,
    ): Beam {
        val n = slotOf.size
        val random = java.util.Random(1)
        var truncated = false
        var frontier = listOf(State(pinned.copyOf(), IntArray(strings) { it }, -1, 0))
        val parents = ArrayList<IntArray>()
        val codes = ArrayList<IntArray>()
        for (i in 0 until n) {
            val p = slotOf[i]
            val d = wanted[i]
            val next = LinkedHashMap<StateKey, State>()
            for ((index, state) in frontier.withIndex()) {
                val col = state.colors
                val candidates = ArrayList<Pair<KnotKind, Boolean>>() // kind, takes the color on a free string
                for (kind in KnotKind.entries) {
                    if (fixed[i] != null && fixed[i] != kind) continue
                    val shown = col[if (kind.showsLeft) p else p + 1]
                    if (shown == d) candidates.add(kind to false) else if (shown < 0) candidates.add(kind to true)
                }
                var list: List<Pair<KnotKind, Boolean>> = candidates
                if (fixed[i] == null) {
                    val matching = candidates.filter { !it.second }
                    if (matching.isNotEmpty()) list = matching
                    else if (col[p] < 0 && col[p + 1] < 0) list = candidates.filter { it.first.showsLeft }
                }
                for ((kind, assign) in list) {
                    val at = if (kind.showsLeft) p else p + 1
                    val colors = col.copyOf()
                    val ids = state.ids.copyOf()
                    if (assign) colors[at] = d
                    if (kind.swaps) {
                        colors[p] = colors[p + 1].also { colors[p + 1] = colors[p] }
                        ids[p] = ids[p + 1].also { ids[p + 1] = ids[p] }
                    }
                    val key = StateKey(colors)
                    if (key in next) continue
                    next[key] = State(colors, ids, index, kind.ordinal * 64 + if (assign) state.ids[at] + 1 else 0)
                }
            }
            if (next.isEmpty()) return Beam(null, null, truncated)
            var kept = next.values.toList()
            if (kept.size > cap) {
                truncated = true
                kept = kept.shuffled(random).take(cap)
            }
            parents.add(IntArray(kept.size) { kept[it].parent })
            codes.add(IntArray(kept.size) { kept[it].code })
            frontier = kept
        }
        val kinds = Array(n) { KnotKind.F }
        val start = IntArray(strings) { -1 }
        var index = 0
        for (i in n - 1 downTo 0) {
            val code = codes[i][index]
            kinds[i] = KnotKind.entries[code / 64]
            val assigned = code % 64 - 1
            if (assigned >= 0) start[assigned] = wanted[i]
            index = parents[i][index]
        }
        for (s in 0 until strings) if (start[s] < 0) start[s] = maxOf(pinned[s], 0)
        return Beam(kinds, start, truncated)
    }

    private fun normalAttempt(
        strings: Int,
        rowOf: List<Int>,
        slotOf: List<Int>,
        wanted: List<Int>,
        pinned: IntArray,
        fixed: List<KnotKind?>,
        random: java.util.Random?,
    ): Attempt {
        val n = slotOf.size
        val arrangement = IntArray(strings) { it }
        val color = pinned.copyOf()
        val chosen = Array(n) { KnotKind.F }
        val options = arrayOfNulls<IntArray>(n)
        val next = IntArray(n)
        val applied = IntArray(n) { -1 }
        val knotAt = HashMap<Int, Int>()
        for (i in 0 until n) knotAt[rowOf[i] * 100 + slotOf[i]] = i
        var nodes = 0

        fun undo(i: Int) {
            val code = applied[i]
            if (code < 0) return
            val kind = KnotKind.entries[code / 64]
            val assigned = code % 64 - 1
            if (kind.swaps) {
                val p = slotOf[i]
                arrangement[p] = arrangement[p + 1].also { arrangement[p + 1] = arrangement[p] }
            }
            if (assigned >= 0) color[assigned] = -1
            applied[i] = -1
        }

        fun optionsFor(i: Int): IntArray {
            val p = slotOf[i]
            val a = arrangement[p]
            val b = arrangement[p + 1]
            val d = wanted[i]
            val candidates = ArrayList<Int>() // code = kind * 64 + assigned + 1
            for (kind in KnotKind.entries) {
                if (fixed[i] != null && fixed[i] != kind) continue
                val shown = if (kind.showsLeft) a else b
                if (color[shown] == d) candidates.add(kind.ordinal * 64) else if (color[shown] < 0) candidates.add(kind.ordinal * 64 + shown + 1)
            }
            if (fixed[i] != null) return candidates.toIntArray()
            // A string that already has the color is shown and a free string stays free (it can still become anything);
            // two free strings are alike, so only the left one takes the color.
            val matching = candidates.filter { it % 64 == 0 }
            var list: List<Int> = if (matching.isNotEmpty()) matching else candidates
            if (matching.isEmpty() && color[a] < 0 && color[b] < 0) list = list.filter { it % 64 - 1 == a }
            // Two choices that leave the same colors in the same order are one choice.
            val seen = HashSet<List<Int>>()
            val out = ArrayList<Int>()
            for (code in list) {
                val kind = KnotKind.entries[code / 64]
                val assigned = code % 64 - 1
                val order = if (kind.swaps) intArrayOf(b, a) else intArrayOf(a, b)
                val key = order.map { if (it == assigned) d else color[it] }
                if (seen.add(key)) out.add(code)
            }
            return out.toIntArray()
        }

        // Whether the string at [slot] is settled for the next row: no knot of this row after [i] will still move it.
        fun settled(i: Int, slot: Int): Boolean {
            if (slot < 0 || slot >= strings) return false
            for (s in intArrayOf(slot, slot - 1)) {
                val j = knotAt[rowOf[i] * 100 + s]
                if (j != null && j > i) return false
            }
            return true
        }

        // The knots of the next row at either side of knot [i] must still be able to get their color.
        fun nextRowFits(i: Int): Boolean {
            val p = slotOf[i]
            for (s in intArrayOf(p - 1, p + 1)) {
                val j = knotAt[(rowOf[i] + 1) * 100 + s] ?: continue
                if (!settled(i, s) || !settled(i, s + 1)) continue
                val a = arrangement[s]
                val b = arrangement[s + 1]
                val d = wanted[j]
                if (color[a] != d && color[b] != d && color[a] >= 0 && color[b] >= 0) return false
            }
            return true
        }

        var i = 0
        while (i < n) {
            if (options[i] == null) {
                val list = optionsFor(i)
                if (random != null) {
                    for (k in list.indices.reversed()) {
                        val other = random.nextInt(k + 1)
                        list[k] = list[other].also { list[other] = list[k] }
                    }
                }
                options[i] = list
                next[i] = 0
            }
            undo(i)
            val list = options[i]!!
            if (next[i] >= list.size) {
                options[i] = null
                i--
                if (i < 0) return Attempt(null, null, true)
                continue
            }
            if (++nodes > ATTEMPT_BUDGET) return Attempt(null, null, false)
            val code = list[next[i]++]
            val kind = KnotKind.entries[code / 64]
            val assigned = code % 64 - 1
            if (assigned >= 0) color[assigned] = wanted[i]
            if (kind.swaps) {
                val p = slotOf[i]
                arrangement[p] = arrangement[p + 1].also { arrangement[p + 1] = arrangement[p] }
            }
            applied[i] = code
            chosen[i] = kind
            if (!nextRowFits(i)) {
                undo(i)
                continue
            }
            i++
        }
        return Attempt(chosen, IntArray(strings) { maxOf(color[it], 0) }, false)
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
