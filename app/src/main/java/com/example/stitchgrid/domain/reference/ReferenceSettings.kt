package com.example.stitchgrid.domain.reference

/** How the reference picture behind the grid is shown. */
data class ReferenceSettings(
    val visible: Boolean = true,
    /** How strong the picture is, from [MIN_OPACITY] to [MAX_OPACITY] percent. */
    val opacityPercent: Int = DEFAULT_OPACITY,
    /** True to stretch the picture over the whole grid; false to fit it inside, keeping its shape. */
    val stretch: Boolean = false,
) {
    fun withOpacity(percent: Int) = copy(opacityPercent = percent.coerceIn(MIN_OPACITY, MAX_OPACITY))

    companion object {
        const val MIN_OPACITY = 10
        const val MAX_OPACITY = 90
        const val DEFAULT_OPACITY = 40
    }
}

/** Where the picture goes, in grid cells measured from the grid's top-left corner. */
data class ReferenceBox(val x: Float, val y: Float, val width: Float, val height: Float)

object ReferenceLayout {
    /** The area of a [gridWidth] by [gridHeight] grid that a picture of [imageWidth] by [imageHeight] pixels covers. */
    fun place(gridWidth: Int, gridHeight: Int, imageWidth: Int, imageHeight: Int, stretch: Boolean): ReferenceBox {
        if (stretch || imageWidth <= 0 || imageHeight <= 0) {
            return ReferenceBox(0f, 0f, gridWidth.toFloat(), gridHeight.toFloat())
        }
        val scale = minOf(gridWidth.toFloat() / imageWidth, gridHeight.toFloat() / imageHeight)
        val w = imageWidth * scale
        val h = imageHeight * scale
        return ReferenceBox((gridWidth - w) / 2f, (gridHeight - h) / 2f, w, h)
    }
}
