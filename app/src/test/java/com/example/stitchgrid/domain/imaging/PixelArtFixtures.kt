package com.example.stitchgrid.domain.imaging

/** Synthetic pixel-art pictures for the grid tests: 12 x 9 cells in three colors. */
object PixelArtFixtures {
    const val COLUMNS = 12
    const val ROWS = 9
    private val COLORS = intArrayOf(0xFFFFFFFF.toInt(), 0xFFC81E1E.toInt(), 0xFF1E1EC8.toInt())

    fun cellColor(col: Int, row: Int): Int = COLORS[(col * 7 + row * 3 + (col * row) % 5) % 3]

    /** The picture with [block] pixels per cell, optional dark grid lines and optional noise of up to ±[noise]. */
    fun picture(block: Int, gridLines: Boolean = false, noise: Int = 0): RgbaImage {
        val w = COLUMNS * block
        val h = ROWS * block
        var seed = 12345L
        val pixels = IntArray(w * h) { i ->
            val x = i % w
            val y = i / w
            var color = if (gridLines && (x % block == 0 || y % block == 0)) {
                0xFF000000.toInt()
            } else {
                cellColor(x / block, y / block)
            }
            if (noise > 0) {
                seed = (seed * 6364136223846793005L + 1442695040888963407L)
                val d = ((seed ushr 33) % (2 * noise + 1)).toInt() - noise
                fun ch(shift: Int) = (((color shr shift) and 0xFF) + d).coerceIn(0, 255) shl shift
                color = (0xFF shl 24) or ch(16) or ch(8) or ch(0)
            }
            color
        }
        return RgbaImage(w, h, pixels)
    }
}
