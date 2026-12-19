package com.example.stitchgrid.domain.imaging

import com.example.stitchgrid.domain.PatternRules
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min

/** The cells of a pixel-art picture: how many, and where they lie. */
class DetectedGrid(val x: GridAxis, val y: GridAxis) {
    val columns: Int get() = x.count
    val rows: Int get() = y.count
}

/**
 * Finds the cell grid of a picture of pixel art and reads one color per cell.
 * Handles scaled-up blocks, charts with grid lines, round beads and stitched fabric, also as JPEG.
 * The picture should be cropped to the grid itself, without number labels around it.
 */
object PixelGridDetector {
    private const val MIN_CELLS = 2
    private const val SAMPLE_SHARE = 0.25
    private const val MERGE_DISTANCE = 36

    /** The grid of [image], or null when none is found (a flat picture, no repeat, or more cells than allowed). */
    fun detect(image: RgbaImage, maxCells: Int = PatternRules.MAX_SIZE): DetectedGrid? {
        var x = GridAxisFinder.find(image, horizontal = true)
        var y = GridAxisFinder.find(image, horizontal = false)
        // A picture with edges in one direction only (stripes) has square cells.
        if (x == null && y != null) x = GridAxisFinder.withPeriod(image.width, y.period)
        if (y == null && x != null) y = GridAxisFinder.withPeriod(image.height, x.period)
        if (x == null || y == null) return null
        if (x.count < MIN_CELLS && y.count < MIN_CELLS) return null
        if (x.count < 1 || y.count < 1 || x.count > maxCells || y.count > maxCells) return null
        return DetectedGrid(x, y)
    }

    /** One pixel per cell: the middle color of each cell's center, with near-identical colors merged. */
    fun sample(image: RgbaImage, grid: DetectedGrid): RgbaImage {
        val pixels = IntArray(grid.columns * grid.rows)
        for (row in 0 until grid.rows) {
            val y0 = grid.y.cellStart(row)
            for (col in 0 until grid.columns) {
                val x0 = grid.x.cellStart(col)
                pixels[row * grid.columns + col] = cellColor(image, x0, x0 + grid.x.period, y0, y0 + grid.y.period)
            }
        }
        return RgbaImage(grid.columns, grid.rows, merge(pixels))
    }

    private fun cellColor(image: RgbaImage, x0: Double, x1: Double, y0: Double, y1: Double): Int {
        val (xa, xb) = window(x0, x1, image.width)
        val (ya, yb) = window(y0, y1, image.height)
        val size = (xb - xa) * (yb - ya)
        val a = IntArray(size)
        val r = IntArray(size)
        val g = IntArray(size)
        val b = IntArray(size)
        var n = 0
        for (y in ya until yb) {
            for (x in xa until xb) {
                val v = image.pixels[y * image.width + x]
                a[n] = v ushr 24
                r[n] = (v shr 16) and 0xFF
                g[n] = (v shr 8) and 0xFF
                b[n] = v and 0xFF
                n++
            }
        }
        return (median(a) shl 24) or (median(r) shl 16) or (median(g) shl 8) or median(b)
    }

    /** The middle part of a cell as a pixel range inside the picture. */
    private fun window(start: Double, end: Double, length: Int): Pair<Int, Int> {
        val center = (start + end) / 2
        val half = (end - start) * SAMPLE_SHARE
        val low = min(max(floor(center - half + 0.5).toInt(), 0), length - 1)
        val high = min(max(floor(center + half + 0.5).toInt(), low + 1), length)
        return Pair(low, high)
    }

    private fun median(values: IntArray): Int {
        values.sort()
        return values[values.size / 2]
    }

    /** Replaces colors that are almost the same by the most common of them, so the palette stays small. */
    private fun merge(pixels: IntArray): IntArray {
        val counts = HashMap<Int, Int>()
        for (p in pixels) if ((p ushr 24) >= OPAQUE) counts.merge(p, 1, Int::plus)
        val reps = ArrayList<Int>()
        val mapped = HashMap<Int, Int>()
        for (color in counts.keys.sortedByDescending { counts.getValue(it) }) {
            val near = reps.firstOrNull { distance(it, color) <= MERGE_DISTANCE }
            if (near == null) reps.add(color)
            mapped[color] = near ?: color
        }
        return IntArray(pixels.size) { i ->
            val p = pixels[i]
            if ((p ushr 24) < OPAQUE) 0 else (mapped.getValue(p) or (0xFF shl 24))
        }
    }

    private const val OPAQUE = 128

    private fun distance(a: Int, b: Int): Int =
        abs(((a shr 16) and 0xFF) - ((b shr 16) and 0xFF)) +
            abs(((a shr 8) and 0xFF) - ((b shr 8) and 0xFF)) +
            abs((a and 0xFF) - (b and 0xFF))
}
