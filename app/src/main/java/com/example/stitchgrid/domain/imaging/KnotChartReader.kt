package com.example.stitchgrid.domain.imaging

import com.example.stitchgrid.domain.PaletteColor
import com.example.stitchgrid.domain.PatternRules
import com.example.stitchgrid.domain.SymbolPool
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.roundToInt
import kotlin.math.sqrt

/**
 * Reads a picture of a friendship-bracelet knot chart (oval knots with dark outlines, as in most online charts)
 * and turns it into a bracelet pattern: one cell per knot, in the brick layout of the bracelet board.
 *
 * The picture is split into areas of one color. Knots are the roundish ones that do not touch the edge of the
 * picture; string lines, outlines and arrows have other shapes. Any knot color works, dark ones too. A knot that is
 * covered (by a watermark, say) is not found and its cell stays empty.
 */
object KnotChartReader {
    private const val SAME_AREA_DISTANCE = 48
    private const val MAX_PIXELS = 4_000_000
    private const val MIN_SIDE = 6
    private const val SAME_COLOR_DISTANCE = 70

    /** The pattern in [image], or null when no knots can be found in it. */
    fun read(image: RgbaImage): ImportResult? {
        val source = shrink(image)
        val label = label(source)
        val knots = findKnots(label.stats) ?: return null
        return layOut(knots)
    }

    private class Component(
        var area: Int,
        var x0: Int,
        var x1: Int,
        var y0: Int,
        var y1: Int,
        var border: Boolean,
        var r: Long = 0,
        var g: Long = 0,
        var b: Long = 0,
    )

    private class Labels(val ids: IntArray, val stats: List<Component>)

    private class Knot(val x: Float, val y: Float, val width: Int, val height: Int, val argb: Int)

    private fun shrink(image: RgbaImage): RgbaImage {
        val n = image.width.toLong() * image.height
        if (n <= MAX_PIXELS) return image
        val step = ceil(sqrt(n.toDouble() / MAX_PIXELS)).toInt()
        val w = max(1, image.width / step)
        val h = max(1, image.height / step)
        val out = IntArray(w * h)
        for (y in 0 until h) for (x in 0 until w) out[y * w + x] = image.pixels[y * step * image.width + x * step]
        return RgbaImage(w, h, out)
    }

    /** The color of a pixel as 0xRRGGBB, where see-through pixels count as white. */
    private fun rgbOf(argb: Int): Int = if ((argb ushr 24) < 128) 0xFFFFFF else argb and 0xFFFFFF

    private fun close(a: Int, b: Int): Boolean =
        abs(((a shr 16) and 0xFF) - ((b shr 16) and 0xFF)) +
            abs(((a shr 8) and 0xFF) - ((b shr 8) and 0xFF)) +
            abs((a and 0xFF) - (b and 0xFF)) <= SAME_AREA_DISTANCE

    /**
     * Splits the picture into areas of one color: from the first pixel of an area, every connected pixel whose color
     * is close to that first pixel's belongs to it. Knots, string lines, outlines and the background all come out as
     * separate areas, whatever their colors are.
     */
    private fun label(image: RgbaImage): Labels {
        val w = image.width
        val h = image.height
        val rgb = IntArray(w * h) { rgbOf(image.pixels[it]) }
        val ids = IntArray(w * h)
        val stats = ArrayList<Component>()
        val stack = IntArray(w * h)
        for (start in ids.indices) {
            if (ids[start] != 0) continue
            val id = stats.size + 1
            val seed = rgb[start]
            val c = Component(0, w, -1, h, -1, false)
            var top = 0
            stack[top++] = start
            ids[start] = id
            while (top > 0) {
                val p = stack[--top]
                val x = p % w
                val y = p / w
                c.area++
                c.r += (rgb[p] shr 16) and 0xFF
                c.g += (rgb[p] shr 8) and 0xFF
                c.b += rgb[p] and 0xFF
                if (x < c.x0) c.x0 = x
                if (x > c.x1) c.x1 = x
                if (y < c.y0) c.y0 = y
                if (y > c.y1) c.y1 = y
                if (x == 0 || y == 0 || x == w - 1 || y == h - 1) c.border = true
                if (x > 0 && ids[p - 1] == 0 && close(rgb[p - 1], seed)) { ids[p - 1] = id; stack[top++] = p - 1 }
                if (x < w - 1 && ids[p + 1] == 0 && close(rgb[p + 1], seed)) { ids[p + 1] = id; stack[top++] = p + 1 }
                if (y > 0 && ids[p - w] == 0 && close(rgb[p - w], seed)) { ids[p - w] = id; stack[top++] = p - w }
                if (y < h - 1 && ids[p + w] == 0 && close(rgb[p + w], seed)) { ids[p + w] = id; stack[top++] = p + w }
            }
            stats.add(c)
        }
        return Labels(ids, stats)
    }

    /** The knot-shaped areas with their middle and their color. */
    private fun findKnots(stats: List<Component>): List<Knot>? {
        val roundish = ArrayList<Component>()
        for (c in stats) {
            val bw = c.x1 - c.x0 + 1
            val bh = c.y1 - c.y0 + 1
            if (c.border || bw < MIN_SIDE || bh < MIN_SIDE) continue
            val fill = c.area.toDouble() / (bw * bh)
            val aspect = bw.toDouble() / bh
            if (fill in 0.5..0.92 && aspect in 0.55..1.25) roundish.add(c)
        }
        if (roundish.isEmpty()) return null
        val areas = roundish.map { it.area }.sorted()
        val median = areas[areas.size / 2]
        val chosen = roundish.filter { it.area in (median * 0.55).toInt()..(median * 1.8).toInt() }
        if (chosen.isEmpty()) return null
        return chosen.map { c ->
            val argb = 0xFF000000.toInt() or
                ((c.r / c.area).toInt() shl 16) or ((c.g / c.area).toInt() shl 8) or (c.b / c.area).toInt()
            Knot((c.x0 + c.x1) / 2f, (c.y0 + c.y1) / 2f, c.x1 - c.x0 + 1, c.y1 - c.y0 + 1, argb)
        }
    }

    /** Puts the knots on the bracelet grid: rows from their heights, slots (half knots) from their positions. */
    private fun layOut(knots: List<Knot>): ImportResult? {
        val rowHeight = rowPitch(knots)
        val y0 = knots.minOf { it.y }
        val rowOf = knots.map { ((it.y - y0) / rowHeight).roundToInt() }

        val x0 = knots.minOf { it.x }
        val slotWidth = slotPitch(knots, rowOf) ?: (knots.map { it.width }.sorted()[knots.size / 2] / 2f)
        val slotOf = knots.map { ((it.x - x0) / slotWidth).roundToInt() }

        val usable = knots.indices.filter { slotOf[it] % 2 == rowOf[it] % 2 }
        if (usable.isEmpty() || usable.size < knots.size * 0.8) return null

        var evenMax = 0
        var oddMax = -1
        for (i in usable) {
            if (rowOf[i] % 2 == 0) evenMax = max(evenMax, slotOf[i]) else oddMax = max(oddMax, slotOf[i])
        }
        val columns = max(max(evenMax / 2 + 1, if (oddMax >= 0) (oddMax + 3) / 2 else 1), PatternRules.MIN_SIZE)
        val rows = max(usable.maxOf { rowOf[it] } + 1, PatternRules.MIN_SIZE)
        if (columns > PatternRules.MAX_SIZE || rows > PatternRules.MAX_SIZE) return null

        val colors = ArrayList<Int>()
        val cells = ShortArray(columns * rows)
        for (i in usable) {
            var index = colors.indexOfFirst { distance(it, knots[i].argb) < SAME_COLOR_DISTANCE }
            if (index < 0) {
                if (colors.size >= SymbolPool.MAX_COLORS) {
                    index = colors.indices.minByOrNull { distance(colors[it], knots[i].argb) }!!
                } else {
                    colors.add(knots[i].argb)
                    index = colors.size - 1
                }
            }
            val column = if (rowOf[i] % 2 == 0) slotOf[i] / 2 else (slotOf[i] - 1) / 2
            cells[rowOf[i] * columns + column] = (index + 1).toShort()
        }
        val palette = colors.mapIndexed { i, argb -> PaletteColor(argb, SymbolPool.symbols[i]) }
        return ImportResult(columns, rows, palette, cells)
    }

    private fun distance(a: Int, b: Int): Int =
        abs(((a shr 16) and 0xFF) - ((b shr 16) and 0xFF)) +
            abs(((a shr 8) and 0xFF) - ((b shr 8) and 0xFF)) +
            abs((a and 0xFF) - (b and 0xFF))

    /** The distance between two rows: the middle of the gaps between neighbouring heights, or one knot's height. */
    private fun rowPitch(knots: List<Knot>): Float {
        val height = knots.map { it.height }.sorted()[knots.size / 2].toFloat()
        val ys = knots.map { it.y }.sorted()
        val centres = ArrayList<Float>()
        var group = ArrayList<Float>()
        for (y in ys) {
            if (group.isNotEmpty() && y - group.last() > height * 0.3f) {
                centres.add(group.average().toFloat())
                group = ArrayList()
            }
            group.add(y)
        }
        centres.add(group.average().toFloat())
        if (centres.size < 2) return height
        val gaps = centres.zipWithNext { a, b -> b - a }.sorted()
        return gaps[gaps.size / 2]
    }

    /** Half the distance between neighbouring knots of one row; null when no row has two knots. */
    private fun slotPitch(knots: List<Knot>, rowOf: List<Int>): Float? {
        val gaps = ArrayList<Float>()
        for (row in rowOf.toSet()) {
            val xs = knots.indices.filter { rowOf[it] == row }.map { knots[it].x }.sorted()
            for (i in 1 until xs.size) gaps.add((xs[i] - xs[i - 1]) / 2f)
        }
        if (gaps.isEmpty()) return null
        gaps.sort()
        return gaps[gaps.size / 2]
    }
}
