package com.example.stitchgrid.domain.imaging

import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/** Picks a small set of colors that stand for a picture's colors (median cut). */
object MedianCut {
    private class Entry(val argb: Int, val count: Int)

    /**
     * Up to [maxColors] opaque colors for [colors]. A picture with no more distinct colors than
     * that keeps exactly those colors.
     */
    fun palette(colors: IntArray, maxColors: Int): List<Int> {
        if (colors.isEmpty() || maxColors <= 0) return emptyList()
        val counts = HashMap<Int, Int>()
        for (c in colors) counts.merge(c or OPAQUE, 1, Int::plus)
        val entries = counts.entries.sortedBy { it.key }.map { Entry(it.key, it.value) }
        if (entries.size <= maxColors) return entries.map { it.argb }

        val boxes = mutableListOf(entries)
        while (boxes.size < maxColors) {
            val index = boxes.indices.filter { boxes[it].size > 1 }.maxByOrNull { widestRange(boxes[it]) } ?: break
            val box = boxes.removeAt(index)
            val channel = widestChannel(box)
            val sorted = box.sortedBy { channelValue(it.argb, channel) }
            val total = sorted.sumOf { it.count }
            var running = 0
            var split = sorted.size / 2
            for (i in sorted.indices) {
                running += sorted[i].count
                if (running * 2 >= total) {
                    split = i + 1
                    break
                }
            }
            split = split.coerceIn(1, sorted.size - 1)
            boxes.add(sorted.subList(0, split))
            boxes.add(sorted.subList(split, sorted.size))
        }
        return boxes.map { average(it) }
    }

    private fun average(box: List<Entry>): Int {
        val total = box.sumOf { it.count }.toDouble()
        val r = (box.sumOf { channelValue(it.argb, 0).toLong() * it.count } / total).roundToInt()
        val g = (box.sumOf { channelValue(it.argb, 1).toLong() * it.count } / total).roundToInt()
        val b = (box.sumOf { channelValue(it.argb, 2).toLong() * it.count } / total).roundToInt()
        return OPAQUE or (r shl 16) or (g shl 8) or b
    }

    private fun widestRange(box: List<Entry>): Int = (0..2).maxOf { range(box, it) }

    private fun widestChannel(box: List<Entry>): Int = (0..2).maxByOrNull { range(box, it) } ?: 0

    private fun range(box: List<Entry>, channel: Int): Int {
        var lo = 255
        var hi = 0
        for (e in box) {
            val v = channelValue(e.argb, channel)
            lo = min(lo, v)
            hi = max(hi, v)
        }
        return hi - lo
    }

    private fun channelValue(argb: Int, channel: Int): Int = (argb shr (16 - 8 * channel)) and 0xFF

    private const val OPAQUE = 0xFF000000.toInt()
}
