package com.example.stitchgrid.domain.imaging

import kotlin.math.max
import kotlin.math.min

/** A picture as ARGB pixels, row by row. */
class RgbaImage(val width: Int, val height: Int, val pixels: IntArray) {
    init {
        require(width > 0 && height > 0) { "Image must not be empty" }
        require(pixels.size == width * height) { "Expected ${width * height} pixels, got ${pixels.size}" }
    }

    /** The part of the picture inside [rect], which must lie inside the picture. */
    fun cropped(rect: CropRect): RgbaImage {
        require(rect.x >= 0 && rect.y >= 0 && rect.x + rect.width <= width && rect.y + rect.height <= height) {
            "Crop is outside the image"
        }
        if (rect.x == 0 && rect.y == 0 && rect.width == width && rect.height == height) return this
        val out = IntArray(rect.width * rect.height)
        for (y in 0 until rect.height) {
            System.arraycopy(pixels, (rect.y + y) * width + rect.x, out, y * rect.width, rect.width)
        }
        return RgbaImage(rect.width, rect.height, out)
    }
}

/** A rectangle of pixels in a picture: top-left corner plus size. */
data class CropRect(val x: Int, val y: Int, val width: Int, val height: Int) {
    companion object {
        const val MIN_SIZE = 2

        fun full(imageWidth: Int, imageHeight: Int) = CropRect(0, 0, imageWidth, imageHeight)

        /** The rectangle between two points in any order, kept inside the picture. Null when it is too small to use. */
        fun between(ax: Int, ay: Int, bx: Int, by: Int, imageWidth: Int, imageHeight: Int): CropRect? {
            val x0 = min(ax, bx).coerceIn(0, imageWidth)
            val x1 = max(ax, bx).coerceIn(0, imageWidth)
            val y0 = min(ay, by).coerceIn(0, imageHeight)
            val y1 = max(ay, by).coerceIn(0, imageHeight)
            val minW = min(MIN_SIZE, imageWidth)
            val minH = min(MIN_SIZE, imageHeight)
            if (x1 - x0 < minW || y1 - y0 < minH) return null
            return CropRect(x0, y0, x1 - x0, y1 - y0)
        }
    }
}
