package com.example.stitchgrid.domain.imaging

import kotlin.math.roundToInt

object PaletteMapper {
    /**
     * Gives every pixel of [image] the number (palette index + 1) of its nearest palette color.
     * Pixels flagged in [skip] get 0 (no stitch). With [dither], Floyd-Steinberg error diffusion
     * spreads the rounding error to neighbours so smooth areas keep their look.
     */
    fun map(image: RgbaImage, palette: IntArray, dither: Boolean, skip: BooleanArray): ShortArray {
        val w = image.width
        val h = image.height
        val out = ShortArray(w * h)
        if (palette.isEmpty()) return out
        val labs = palette.map { ColorDistance.toLab(it) }

        if (!dither) {
            for (i in out.indices) {
                if (skip[i]) continue
                out[i] = (ColorDistance.nearestIndex(ColorDistance.toLab(image.pixels[i]), labs) + 1).toShort()
            }
            return out
        }

        var current = Array(3) { FloatArray(w + 2) }
        var next = Array(3) { FloatArray(w + 2) }
        for (y in 0 until h) {
            for (x in 0 until w) {
                val i = y * w + x
                if (skip[i]) continue
                val p = image.pixels[i]
                val r = clamp(((p shr 16) and 0xFF) + current[0][x + 1])
                val g = clamp(((p shr 8) and 0xFF) + current[1][x + 1])
                val b = clamp((p and 0xFF) + current[2][x + 1])
                val adjusted = (0xFF shl 24) or (r.roundToInt() shl 16) or (g.roundToInt() shl 8) or b.roundToInt()
                val index = ColorDistance.nearestIndex(ColorDistance.toLab(adjusted), labs)
                out[i] = (index + 1).toShort()
                val chosen = palette[index]
                spread(current, next, x + 1, 0, r - ((chosen shr 16) and 0xFF))
                spread(current, next, x + 1, 1, g - ((chosen shr 8) and 0xFF))
                spread(current, next, x + 1, 2, b - (chosen and 0xFF))
            }
            val done = current
            current = next
            next = done
            for (channel in next) channel.fill(0f)
        }
        return out
    }

    private fun spread(current: Array<FloatArray>, next: Array<FloatArray>, x: Int, channel: Int, error: Float) {
        current[channel][x + 1] += error * 7f / 16f
        next[channel][x - 1] += error * 3f / 16f
        next[channel][x] += error * 5f / 16f
        next[channel][x + 1] += error * 1f / 16f
    }

    private fun clamp(value: Float): Float = value.coerceIn(0f, 255f)
}
