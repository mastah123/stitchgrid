package com.example.stitchgrid.domain.imaging

import com.example.stitchgrid.domain.PatternRules
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.roundToInt

object ImageScaler {
    /** Size that keeps the picture's shape with its longer side equal to [longSide] (kept within the allowed grid size). */
    fun targetSize(sourceWidth: Int, sourceHeight: Int, longSide: Int): Pair<Int, Int> {
        val side = longSide.coerceIn(PatternRules.MIN_SIZE, PatternRules.MAX_SIZE)
        val scale = side.toDouble() / max(sourceWidth, sourceHeight)
        val w = (sourceWidth * scale).roundToInt().coerceIn(PatternRules.MIN_SIZE, PatternRules.MAX_SIZE)
        val h = (sourceHeight * scale).roundToInt().coerceIn(PatternRules.MIN_SIZE, PatternRules.MAX_SIZE)
        return w to h
    }

    /**
     * Resizes by averaging the source pixels that fall in each new pixel (transparent pixels count
     * less in the color but are kept in the alpha). Enlarging repeats pixels.
     */
    fun scale(image: RgbaImage, newWidth: Int, newHeight: Int): RgbaImage {
        if (newWidth == image.width && newHeight == image.height) return image
        val out = IntArray(newWidth * newHeight)
        for (ny in 0 until newHeight) {
            val y0 = floor(ny.toDouble() * image.height / newHeight).toInt().coerceIn(0, image.height - 1)
            val y1 = max(y0 + 1, ceil((ny + 1).toDouble() * image.height / newHeight).toInt()).coerceAtMost(image.height)
            for (nx in 0 until newWidth) {
                val x0 = floor(nx.toDouble() * image.width / newWidth).toInt().coerceIn(0, image.width - 1)
                val x1 = max(x0 + 1, ceil((nx + 1).toDouble() * image.width / newWidth).toInt()).coerceAtMost(image.width)
                var sumA = 0L
                var sumR = 0L
                var sumG = 0L
                var sumB = 0L
                for (y in y0 until y1) {
                    for (x in x0 until x1) {
                        val p = image.pixels[y * image.width + x]
                        val a = (p ushr 24) and 0xFF
                        sumA += a
                        sumR += ((p shr 16) and 0xFF) * a
                        sumG += ((p shr 8) and 0xFF) * a
                        sumB += (p and 0xFF) * a
                    }
                }
                val count = (y1 - y0) * (x1 - x0)
                val alpha = (sumA.toDouble() / count).roundToInt()
                out[ny * newWidth + nx] = if (sumA == 0L) {
                    0
                } else {
                    (alpha shl 24) or
                        ((sumR.toDouble() / sumA).roundToInt() shl 16) or
                        ((sumG.toDouble() / sumA).roundToInt() shl 8) or
                        (sumB.toDouble() / sumA).roundToInt()
                }
            }
        }
        return RgbaImage(newWidth, newHeight, out)
    }
}
