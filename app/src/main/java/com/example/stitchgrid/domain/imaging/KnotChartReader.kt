package com.example.stitchgrid.domain.imaging

import com.example.stitchgrid.domain.PaletteColor
import com.example.stitchgrid.domain.PatternRules
import com.example.stitchgrid.domain.SymbolPool
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.ln
import kotlin.math.max
import kotlin.math.roundToInt
import kotlin.math.sqrt

/**
 * Reads a picture of a friendship-bracelet knot chart (oval knots with an arrow in each, as in most online charts)
 * and turns it into a bracelet pattern: one cell per knot, in the brick layout of the bracelet board.
 *
 * 1. The picture is split into areas of one color.
 * 2. Knots are the roundish areas with an arrow (a mark of strongly different color) in the middle; the
 *    gaps between knots, string lines and photos around the chart have no arrow or the wrong shape.
 * 3. The biggest connected group of knots of one size is the chart. Its knots give the grid of rows and
 *    half-knot columns.
 * 4. Every place of that grid is then read once more, in a ring around the middle of the knot where the arrow
 *    is not, so knots that were merged with their strings or hidden by a watermark are read too.
 */
object KnotChartReader {
    /** How strict the search for knots is; charts that are not found with the first set are tried with looser ones. */
    private class Params(
        val nextPixel: Int,
        val sameArea: Int,
        val arrowContrast: Int,
        val minArrowShare: Double,
        val maxArrowShare: Double,
        val minFill: Double,
        val maxFill: Double,
        val minAspect: Double,
        val maxAspect: Double,
    )

    private val PARAM_SETS = listOf(
        Params(28, 140, 150, 0.03, 0.65, 0.35, 0.92, 0.55, 1.25),
        Params(40, 170, 110, 0.02, 0.7, 0.25, 0.95, 0.45, 1.4),
        Params(60, 220, 80, 0.015, 0.8, 0.2, 0.97, 0.4, 1.6),
    )
    private const val MAX_PIXELS = 4_000_000
    private const val MIN_SIDE = 6
    private const val SAME_COLOR_DISTANCE = 70
    private const val MIN_RING = 0.55
    private const val MAX_RING = 0.8

    /** The pattern in [image], or null when no chart can be found in it. */
    fun read(image: RgbaImage): ImportResult? {
        val source = shrink(image)
        val rgb = IntArray(source.width * source.height) { rgbOf(source.pixels[it]) }
        for (params in PARAM_SETS) {
            val areas = label(source.width, source.height, rgb, params)
            val knots = findKnots(source.width, source.height, rgb, areas, params) ?: continue
            layOut(source.width, source.height, rgb, knots)?.let { return it }
        }
        return null
    }

    private class Area(
        var size: Int,
        var x0: Int,
        var x1: Int,
        var y0: Int,
        var y1: Int,
        var border: Boolean,
        var r: Long = 0,
        var g: Long = 0,
        var b: Long = 0,
    ) {
        val width get() = x1 - x0 + 1
        val height get() = y1 - y0 + 1
        val middleX get() = (x0 + x1) / 2f
        val middleY get() = (y0 + y1) / 2f
        val mean get() = ((r / size).toInt() shl 16) or ((g / size).toInt() shl 8) or (b / size).toInt()
    }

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

    private fun distance(a: Int, b: Int): Int =
        abs(((a shr 16) and 0xFF) - ((b shr 16) and 0xFF)) +
            abs(((a shr 8) and 0xFF) - ((b shr 8) and 0xFF)) +
            abs((a and 0xFF) - (b and 0xFF))

    /**
     * Splits the picture into areas of one color. An area grows from its first pixel to a neighbour whose color is
     * close to the pixel it came from (so edges stop it) and not too far from the first pixel (so slow
     * gradients and photos do not run on). The ids are not needed afterwards, only the areas' shapes and colors.
     */
    private fun label(w: Int, h: Int, rgb: IntArray, params: Params): List<Area> {
        val ids = BooleanArray(w * h)
        val areas = ArrayList<Area>()
        val stack = IntArray(w * h)
        for (start in ids.indices) {
            if (ids[start]) continue
            val seed = rgb[start]
            val a = Area(0, w, -1, h, -1, false)
            var top = 0
            stack[top++] = start
            ids[start] = true
            while (top > 0) {
                val p = stack[--top]
                val x = p % w
                val y = p / w
                a.size++
                a.r += (rgb[p] shr 16) and 0xFF
                a.g += (rgb[p] shr 8) and 0xFF
                a.b += rgb[p] and 0xFF
                if (x < a.x0) a.x0 = x
                if (x > a.x1) a.x1 = x
                if (y < a.y0) a.y0 = y
                if (y > a.y1) a.y1 = y
                if (x == 0 || y == 0 || x == w - 1 || y == h - 1) a.border = true
                for (q in intArrayOf(if (x > 0) p - 1 else -1, if (x < w - 1) p + 1 else -1, if (y > 0) p - w else -1, if (y < h - 1) p + w else -1)) {
                    if (q < 0 || ids[q]) continue
                    if (distance(rgb[q], rgb[p]) <= params.nextPixel && distance(rgb[q], seed) <= params.sameArea) {
                        ids[q] = true
                        stack[top++] = q
                    }
                }
            }
            areas.add(a)
        }
        return areas
    }

    /** The share of the knot's middle that is covered by an arrow: pixels that are very different from the knot's color. */
    private fun arrowShare(w: Int, h: Int, rgb: IntArray, a: Area, contrast: Int): Double {
        val cx = a.middleX
        val cy = a.middleY
        val rx = a.width / 2f
        val ry = a.height / 2f
        var inside = 0
        var arrow = 0
        for (y in a.y0..a.y1) {
            for (x in a.x0..a.x1) {
                val nx = (x - cx) / rx
                val ny = (y - cy) / ry
                if (nx * nx + ny * ny > 0.62 * 0.62) continue
                inside++
                if (distance(rgb[y * w + x], a.mean) > contrast) arrow++
            }
        }
        return if (inside == 0) 0.0 else arrow.toDouble() / inside
    }

    private fun findKnots(w: Int, h: Int, rgb: IntArray, areas: List<Area>, params: Params): List<Area>? {
        val withArrow = areas.filter {
            if (it.border || it.width < MIN_SIDE || it.height < MIN_SIDE) return@filter false
            val fill = it.size.toDouble() / (it.width * it.height)
            val aspect = it.width.toDouble() / it.height
            fill in params.minFill..params.maxFill && aspect in params.minAspect..params.maxAspect &&
                arrowShare(w, h, rgb, it, params.arrowContrast) in params.minArrowShare..params.maxArrowShare
        }
        if (withArrow.isEmpty()) return null

        // The most common size, weighing by the room the areas take: noise is many and tiny.
        fun box(a: Area) = a.width * a.height
        val bins = withArrow.groupBy { (ln(box(it).toDouble()) / 0.3).roundToInt() }
        val bestBin = bins.keys.maxByOrNull { b -> (b - 1..b + 1).sumOf { k -> bins[k].orEmpty().sumOf { box(it) } } }!!
        val sameSize = (bestBin - 1..bestBin + 1).flatMap { bins[it].orEmpty() }
        val median = sameSize.map { box(it) }.sorted()[sameSize.size / 2]
        val sized = sameSize.filter { box(it) in (median * 0.65).toInt()..(median * 1.5).toInt() }

        // The biggest group of knots that touch each other's neighbourhood.
        val reach = 2.3f * sized.map { it.height }.sorted()[sized.size / 2]
        val seen = BooleanArray(sized.size)
        var best = emptyList<Area>()
        for (first in sized.indices) {
            if (seen[first]) continue
            val group = ArrayList<Area>()
            val todo = ArrayDeque<Int>()
            todo.add(first)
            seen[first] = true
            while (todo.isNotEmpty()) {
                val a = todo.removeLast()
                group.add(sized[a])
                for (b in sized.indices) {
                    if (seen[b]) continue
                    val dx = sized[a].middleX - sized[b].middleX
                    val dy = sized[a].middleY - sized[b].middleY
                    if (dx * dx + dy * dy <= reach * reach) {
                        seen[b] = true
                        todo.add(b)
                    }
                }
            }
            if (group.size > best.size) best = group
        }
        return best.takeIf { it.isNotEmpty() }
    }

    /** Puts the knots on the bracelet grid and reads the color at every place of it. */
    private fun layOut(w: Int, h: Int, rgb: IntArray, knots: List<Area>): ImportResult? {
        val rowPitch = rowPitch(knots)
        val y0 = knots.minOf { it.middleY }
        val rowOf = knots.map { ((it.middleY - y0) / rowPitch).roundToInt() }
        val xMin = knots.minOf { it.middleX }
        val slotPitch = slotPitch(knots, rowOf) ?: (knots.map { it.width }.sorted()[knots.size / 2] / 2f)

        // The leftmost knot found need not be in the first row, so the left edge of the grid may be one place further out.
        fun slots(origin: Float) = knots.map { ((it.middleX - origin) / slotPitch).roundToInt() }
        fun good(slotOf: List<Int>) = knots.indices.count { slotOf[it] % 2 == rowOf[it] % 2 }
        val plain = slots(xMin)
        val shifted = slots(xMin - slotPitch)
        val slotOf = if (good(shifted) > good(plain)) shifted else plain
        val x0 = if (slotOf === shifted) xMin - slotPitch else xMin

        val ok = knots.indices.filter { slotOf[it] % 2 == rowOf[it] % 2 }
        if (ok.isEmpty() || ok.size < knots.size * 0.8) return null

        // Fit the grid lines through the found knots, so the places in between are placed well.
        val (slopeX, startX) = fit(ok.map { slotOf[it].toFloat() }, ok.map { knots[it].middleX }) ?: (slotPitch to x0)
        val (slopeY, startY) = fit(ok.map { rowOf[it].toFloat() }, ok.map { knots[it].middleY }) ?: (rowPitch to y0)
        if (slopeX <= 1f || slopeY <= 1f) return null
        val rx = knots.map { it.width }.sorted()[knots.size / 2] / 2f
        val ry = knots.map { it.height }.sorted()[knots.size / 2] / 2f

        // Knots that were not found (strings of their own color run into them) are still on the grid: go on from
        // the found ones in every direction while the places still look like knots (one even color in the ring).
        fun looksLikeKnot(row: Int, slot: Int): Boolean = looksLikeKnot(w, h, rgb, startX + slot * slopeX, startY + row * slopeY, rx, ry)
        val minSlot = ceil((rx * 1.05f - startX) / slopeX).toInt()
        val maxSlot = ((w - 1 - rx * 1.05f - startX) / slopeX).toInt()
        val minRow = ceil((ry * 1.05f - startY) / slopeY).toInt()
        val maxRow = ((h - 1 - ry * 1.05f - startY) / slopeY).toInt()
        var sLo = ok.minOf { slotOf[it] }
        var sHi = ok.maxOf { slotOf[it] }
        var rLo = ok.minOf { rowOf[it] }
        var rHi = ok.maxOf { rowOf[it] }
        fun columnLooksLikeKnots(slot: Int): Boolean {
            val rows = (rLo..rHi).filter { it % 2 == Math.floorMod(slot, 2) }
            return rows.isNotEmpty() && rows.count { looksLikeKnot(it, slot) } >= rows.size * 0.6
        }
        fun rowLooksLikeKnots(row: Int): Boolean {
            val columns = (sLo..sHi).filter { Math.floorMod(it, 2) == Math.floorMod(row, 2) }
            return columns.isNotEmpty() && columns.count { looksLikeKnot(row, it) } >= columns.size * 0.6
        }
        while (sLo - 1 >= minSlot && columnLooksLikeKnots(sLo - 1)) sLo--
        while (sHi + 1 <= maxSlot && columnLooksLikeKnots(sHi + 1)) sHi++
        while (rLo - 1 >= minRow && rowLooksLikeKnots(rLo - 1)) rLo--
        while (rHi + 1 <= maxRow && rowLooksLikeKnots(rHi + 1)) rHi++
        // Row 0 is an even row, which starts at slot 0 (see the board), so both bases must have the same parity.
        if (Math.floorMod(sLo - rLo, 2) != 0) rLo++
        if (rLo > rHi || sLo > sHi) return null

        val places = ArrayList<Triple<Int, Int, Int>>() // row, slot, color
        for (row in rLo..rHi) {
            for (slot in sLo..sHi) {
                if (Math.floorMod(slot, 2) != Math.floorMod(row, 2)) continue
                val color = ringColor(w, h, rgb, startX + slot * slopeX, startY + row * slopeY, rx, ry) ?: continue
                places.add(Triple(row - rLo, slot - sLo, color))
            }
        }
        if (places.isEmpty()) return null

        var evenMax = 0
        var oddMax = -1
        for ((row, slot, _) in places) if (row % 2 == 0) evenMax = max(evenMax, slot) else oddMax = max(oddMax, slot)
        val columns = max(max(evenMax / 2 + 1, if (oddMax >= 0) (oddMax + 3) / 2 else 1), PatternRules.MIN_SIZE)
        val rows = max(rHi - rLo + 1, PatternRules.MIN_SIZE)
        if (columns > PatternRules.MAX_SIZE || rows > PatternRules.MAX_SIZE) return null

        val colors = ArrayList<Int>()
        val cells = ShortArray(columns * rows)
        for ((row, slot, color) in places) {
            var index = colors.indexOfFirst { distance(it, color) < SAME_COLOR_DISTANCE }
            if (index < 0) {
                if (colors.size >= SymbolPool.MAX_COLORS) {
                    index = colors.indices.minByOrNull { distance(colors[it], color) }!!
                } else {
                    colors.add(color)
                    index = colors.size - 1
                }
            }
            val column = if (row % 2 == 0) slot / 2 else (slot - 1) / 2
            cells[row * columns + column] = (index + 1).toShort()
        }
        val palette = colors.mapIndexed { i, rgbValue -> PaletteColor(0xFF000000.toInt() or rgbValue, SymbolPool.symbols[i]) }
        return ImportResult(columns, rows, palette, cells)
    }

    /** Whether the place at ([cx], [cy]) is a knot: an even color in the ring and an arrow in the middle. */
    private fun looksLikeKnot(w: Int, h: Int, rgb: IntArray, cx: Float, cy: Float, rx: Float, ry: Float): Boolean {
        val colors = ArrayList<Int>()
        for (y in max(0, (cy - ry).toInt())..minOf(h - 1, (cy + ry).toInt() + 1)) {
            for (x in max(0, (cx - rx).toInt())..minOf(w - 1, (cx + rx).toInt() + 1)) {
                val nx = (x - cx) / rx
                val ny = (y - cy) / ry
                val d = nx * nx + ny * ny
                if (d < MIN_RING * MIN_RING || d > MAX_RING * MAX_RING) continue
                colors.add(rgb[y * w + x])
            }
        }
        if (colors.size < 8) return false
        fun middle(shift: Int) = colors.map { (it shr shift) and 0xFF }.sorted()[colors.size / 2]
        val median = (middle(16) shl 16) or (middle(8) shl 8) or middle(0)
        if (colors.count { distance(it, median) <= 90 } < colors.size * 0.8) return false

        var inside = 0
        var arrow = 0
        for (y in max(0, (cy - ry).toInt())..minOf(h - 1, (cy + ry).toInt() + 1)) {
            for (x in max(0, (cx - rx).toInt())..minOf(w - 1, (cx + rx).toInt() + 1)) {
                val nx = (x - cx) / rx
                val ny = (y - cy) / ry
                if (nx * nx + ny * ny > 0.5 * 0.5) continue
                inside++
                if (distance(rgb[y * w + x], median) > 120) arrow++
            }
        }
        return inside > 0 && arrow.toDouble() / inside in 0.02..0.7
    }

    /** The color of a knot read from a ring around its middle (the arrow is in the middle, the outline outside). */
    private fun ringColor(w: Int, h: Int, rgb: IntArray, cx: Float, cy: Float, rx: Float, ry: Float): Int? {
        val reds = ArrayList<Int>()
        val greens = ArrayList<Int>()
        val blues = ArrayList<Int>()
        for (y in max(0, (cy - ry).toInt())..minOf(h - 1, (cy + ry).toInt() + 1)) {
            for (x in max(0, (cx - rx).toInt())..minOf(w - 1, (cx + rx).toInt() + 1)) {
                val nx = (x - cx) / rx
                val ny = (y - cy) / ry
                val d = nx * nx + ny * ny
                if (d < MIN_RING * MIN_RING || d > MAX_RING * MAX_RING) continue
                val c = rgb[y * w + x]
                reds.add((c shr 16) and 0xFF)
                greens.add((c shr 8) and 0xFF)
                blues.add(c and 0xFF)
            }
        }
        if (reds.size < 8) return null
        fun middle(list: List<Int>) = list.sorted()[list.size / 2]
        return (middle(reds) shl 16) or (middle(greens) shl 8) or middle(blues)
    }

    /** Least-squares line y = slope * x + start through the points; null when all x are equal. */
    private fun fit(xs: List<Float>, ys: List<Float>): Pair<Float, Float>? {
        val mx = xs.average()
        val my = ys.average()
        val sxx = xs.sumOf { (it - mx) * (it - mx) }
        if (sxx < 1e-6) return null
        val sxy = xs.indices.sumOf { (xs[it] - mx) * (ys[it] - my) }
        val slope = sxy / sxx
        return slope.toFloat() to (my - slope * mx).toFloat()
    }

    /** The distance between two rows: the middle of the gaps between neighbouring heights, or one knot's height. */
    private fun rowPitch(knots: List<Area>): Float {
        val height = knots.map { it.height }.sorted()[knots.size / 2].toFloat()
        val ys = knots.map { it.middleY }.sorted()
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
    private fun slotPitch(knots: List<Area>, rowOf: List<Int>): Float? {
        val gaps = ArrayList<Float>()
        for (row in rowOf.toSet()) {
            val xs = knots.indices.filter { rowOf[it] == row }.map { knots[it].middleX }.sorted()
            for (i in 1 until xs.size) gaps.add((xs[i] - xs[i - 1]) / 2f)
        }
        if (gaps.isEmpty()) return null
        gaps.sort()
        return gaps[gaps.size / 2]
    }
}
