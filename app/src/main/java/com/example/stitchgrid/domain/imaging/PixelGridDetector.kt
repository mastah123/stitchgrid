package com.example.stitchgrid.domain.imaging

import com.example.stitchgrid.domain.PatternRules
import kotlin.math.abs

/** The number of pixel-art cells across and down. */
class DetectedGrid(val columns: Int, val rows: Int, val cellSize: Int)

/**
 * Finds the grid of a picture made of equal square blocks (pixel art that was scaled up).
 * A block edge is any column or row whose pixels differ from the one before it; the block size
 * is the greatest common divisor of all edge positions.
 */
object PixelGridDetector {
    const val DEFAULT_TOLERANCE = 10

    /** The grid of [image], or null when none is found (a flat picture, noise, or more cells than allowed). */
    fun detect(image: RgbaImage, tolerance: Int = DEFAULT_TOLERANCE, maxCells: Int = PatternRules.MAX_SIZE): DetectedGrid? {
        val w = image.width
        val h = image.height
        var columnGcd = 0
        for (x in 1 until w) {
            if (columnDiffers(image, x, tolerance)) columnGcd = gcd(columnGcd, x)
            if (columnGcd == 1) break
        }
        var rowGcd = 0
        for (y in 1 until h) {
            if (rowDiffers(image, y, tolerance)) rowGcd = gcd(rowGcd, y)
            if (rowGcd == 1) break
        }
        val size = when {
            columnGcd == 0 && rowGcd == 0 -> return null
            columnGcd == 0 -> rowGcd
            rowGcd == 0 -> columnGcd
            else -> gcd(columnGcd, rowGcd)
        }
        val columns = (w + size - 1) / size
        val rows = (h + size - 1) / size
        if (columns > maxCells || rows > maxCells) return null
        return DetectedGrid(columns, rows, size)
    }

    private fun columnDiffers(image: RgbaImage, x: Int, tolerance: Int): Boolean {
        for (y in 0 until image.height) {
            val i = y * image.width + x
            if (differs(image.pixels[i - 1], image.pixels[i], tolerance)) return true
        }
        return false
    }

    private fun rowDiffers(image: RgbaImage, y: Int, tolerance: Int): Boolean {
        val above = (y - 1) * image.width
        val here = y * image.width
        for (x in 0 until image.width) {
            if (differs(image.pixels[above + x], image.pixels[here + x], tolerance)) return true
        }
        return false
    }

    private fun differs(a: Int, b: Int, tolerance: Int): Boolean =
        abs((a ushr 24) - (b ushr 24)) > tolerance ||
            abs(((a shr 16) and 0xFF) - ((b shr 16) and 0xFF)) > tolerance ||
            abs(((a shr 8) and 0xFF) - ((b shr 8) and 0xFF)) > tolerance ||
            abs((a and 0xFF) - (b and 0xFF)) > tolerance

    private fun gcd(a: Int, b: Int): Int {
        var x = a
        var y = b
        while (y != 0) {
            val t = x % y
            x = y
            y = t
        }
        return x
    }
}
