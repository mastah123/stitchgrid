package com.example.stitchgrid.domain.export

/**
 * A knot chart on a straight grid: every row has one knot per column, and one thread per color does all the knots
 * of that color. Row 1 is tied from left to right, the next from right to left, and so on.
 * A thread enters from the side the row starts on when its color first appears, and leaves in the direction of
 * the row where its color appears for the last time.
 */
class ThreadKnotChart(
    val width: Int,
    val rows: Int,
    /** The color of every cell, row by row. */
    val argb: IntArray,
    /** The thread colors in the order the threads enter; thread [i] has the letter [letter] (i). */
    val colors: List<Int>,
    val runs: List<Run>,
    val links: List<Link>,
    val labels: List<Label>,
) {
    /** Knots of one thread side by side in [row], from column [from] (where it starts) to [to] (where it leaves). */
    class Run(val thread: Int, val row: Int, val from: Int, val to: Int)

    /** The thread goes from the end of one run to the start of its next run in another row. */
    class Link(val thread: Int, val fromRow: Int, val fromColumn: Int, val toRow: Int, val toColumn: Int)

    /** A letter at the edge of [row]: where the thread comes in ([enters]) or where it leaves. */
    class Label(val thread: Int, val row: Int, val atRight: Boolean, val enters: Boolean)

    fun argbAt(row: Int, column: Int): Int = argb[row * width + column]

    fun letter(thread: Int): String = KnotInstructions.stringLetter(thread)

    /** What to tie in [row]: the threads and how many knots each does, in tying order, and the threads coming in or leaving. */
    fun rowSteps(row: Int): RowSteps = RowSteps(
        rightwards = rightwards(row),
        steps = runs.filter { it.row == row }.map { letter(it.thread) to Math.abs(it.to - it.from) + 1 },
        enters = labels.filter { it.row == row && it.enters }.map { letter(it.thread) },
        leaves = labels.filter { it.row == row && !it.enters }.map { letter(it.thread) },
    )

    class RowSteps(val rightwards: Boolean, val steps: List<Pair<String, Int>>, val enters: List<String>, val leaves: List<String>)

    /** True when [row] is tied from left to right. */
    fun rightwards(row: Int): Boolean = ThreadKnots.rightwards(row)
}

object ThreadKnots {
    const val MAX_WIDTH = 500
    const val MAX_ROWS = 500

    fun rightwards(row: Int): Boolean = row % 2 == 0

    /** The chart of [cells] (colors from [argbOf]), or null when there is nothing to tie. */
    fun build(cells: ShortArray, width: Int, height: Int, argbOf: (Short) -> Int): ThreadKnotChart? {
        if (width < 1 || height < 1 || width > MAX_WIDTH || height > MAX_ROWS || cells.size < width * height) return null
        if (cells.all { it == 0.toShort() }) return null
        val argb = IntArray(width * height) { argbOf(cells[it]) }
        val colors = ArrayList<Int>()
        val runs = ArrayList<ThreadKnotChart.Run>()
        val links = ArrayList<ThreadKnotChart.Link>()
        val firstRun = HashMap<Int, ThreadKnotChart.Run>()
        val lastRun = HashMap<Int, ThreadKnotChart.Run>()
        for (row in 0 until height) {
            val right = rightwards(row)
            var i = 0
            while (i < width) {
                val start = if (right) i else width - 1 - i
                val color = argb[row * width + start]
                var length = 1
                while (i + length < width) {
                    val next = if (right) i + length else width - 1 - (i + length)
                    if (argb[row * width + next] != color) break
                    length++
                }
                val end = if (right) start + length - 1 else start - length + 1
                if (color !in colors) colors.add(color)
                val thread = colors.indexOf(color)
                val run = ThreadKnotChart.Run(thread, row, start, end)
                val before = lastRun[thread]
                if (before != null && before.row != row) links.add(ThreadKnotChart.Link(thread, before.row, before.to, row, start))
                if (before == null) firstRun[thread] = run
                lastRun[thread] = run
                runs.add(run)
                i += length
            }
        }
        val labels = ArrayList<ThreadKnotChart.Label>()
        for (thread in colors.indices) {
            val first = firstRun[thread] ?: continue
            val last = lastRun[thread] ?: continue
            labels.add(ThreadKnotChart.Label(thread, first.row, !rightwards(first.row), true))
            labels.add(ThreadKnotChart.Label(thread, last.row, rightwards(last.row), false))
        }
        return ThreadKnotChart(width, height, argb, colors, runs, links, labels)
    }
}
