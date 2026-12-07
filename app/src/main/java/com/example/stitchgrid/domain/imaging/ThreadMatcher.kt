package com.example.stitchgrid.domain.imaging

import com.example.stitchgrid.domain.ThreadColor

object ThreadMatcher {
    /** The thread closest to [argb], or null when [threads] is empty. */
    fun nearest(argb: Int, threads: List<ThreadColor>): ThreadColor? {
        if (threads.isEmpty()) return null
        return threads[ColorDistance.nearestIndex(ColorDistance.toLab(argb), threads.map { ColorDistance.toLab(it.argb) })]
    }

    /** The nearest thread for each color in [colors], without repeats, in order. */
    fun snap(colors: List<Int>, threads: List<ThreadColor>): List<ThreadColor> {
        if (threads.isEmpty()) return emptyList()
        val labs = threads.map { ColorDistance.toLab(it.argb) }
        val out = LinkedHashSet<ThreadColor>()
        for (c in colors) out.add(threads[ColorDistance.nearestIndex(ColorDistance.toLab(c), labs)])
        return out.toList()
    }
}
