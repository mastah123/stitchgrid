package com.example.stitchgrid.domain.imaging

object BackgroundRemover {
    const val OPAQUE_ALPHA = 128

    /**
     * Marks the background: the most common color along the picture's edge, plus every pixel
     * connected to the edge whose color is within [tolerance] (Lab distance) of it. Transparent
     * pixels are not marked here. Returns one flag per pixel, true for background.
     */
    fun mask(image: RgbaImage, tolerance: Double): BooleanArray {
        val w = image.width
        val h = image.height
        val mask = BooleanArray(w * h)
        val edge = ArrayList<Int>()
        for (x in 0 until w) {
            edge.add(x)
            edge.add((h - 1) * w + x)
        }
        for (y in 0 until h) {
            edge.add(y * w)
            edge.add(y * w + w - 1)
        }

        val counts = HashMap<Int, Int>()
        for (i in edge) if (isOpaque(image.pixels[i])) counts.merge(image.pixels[i] and 0xFFFFFF, 1, Int::plus)
        val background = counts.entries.sortedWith(compareByDescending<Map.Entry<Int, Int>> { it.value }.thenBy { it.key })
            .firstOrNull()?.key ?: return mask
        val backgroundLab = ColorDistance.toLab(background)

        fun matches(i: Int) =
            isOpaque(image.pixels[i]) && ColorDistance.distance(ColorDistance.toLab(image.pixels[i]), backgroundLab) <= tolerance

        val queue = ArrayDeque<Int>()
        for (i in edge) {
            if (!mask[i] && matches(i)) {
                mask[i] = true
                queue.addLast(i)
            }
        }
        while (queue.isNotEmpty()) {
            val i = queue.removeFirst()
            val x = i % w
            val y = i / w
            for ((nx, ny) in listOf(x - 1 to y, x + 1 to y, x to y - 1, x to y + 1)) {
                if (nx !in 0 until w || ny !in 0 until h) continue
                val n = ny * w + nx
                if (!mask[n] && matches(n)) {
                    mask[n] = true
                    queue.addLast(n)
                }
            }
        }
        return mask
    }

    fun isOpaque(argb: Int): Boolean = ((argb ushr 24) and 0xFF) >= OPAQUE_ALPHA
}
