package com.example.stitchgrid.domain

/** The four sides of a grid. */
enum class CropSide { LEFT, TOP, RIGHT, BOTTOM }

/**
 * How far each edge of the grid moves: positive adds empty rows or columns, negative removes
 * them. The new size must stay inside [PatternRules.MIN_SIZE]..[PatternRules.MAX_SIZE].
 */
data class CropMargins(val left: Int = 0, val top: Int = 0, val right: Int = 0, val bottom: Int = 0) {
    val isEmpty: Boolean get() = left == 0 && top == 0 && right == 0 && bottom == 0

    fun newWidth(width: Int): Int = width + left + right

    fun newHeight(height: Int): Int = height + top + bottom

    fun isValid(width: Int, height: Int): Boolean =
        newWidth(width) in PatternRules.MIN_SIZE..PatternRules.MAX_SIZE &&
            newHeight(height) in PatternRules.MIN_SIZE..PatternRules.MAX_SIZE

    fun get(side: CropSide): Int = when (side) {
        CropSide.LEFT -> left
        CropSide.TOP -> top
        CropSide.RIGHT -> right
        CropSide.BOTTOM -> bottom
    }

    /** True when any edge moves inwards, which removes stitches. */
    fun removes(): Boolean = left < 0 || top < 0 || right < 0 || bottom < 0

    /**
     * Sets one [side] to [value], limited so that the grid keeps a valid size for a pattern of
     * [width] x [height]. The other sides stay as they are.
     */
    fun with(side: CropSide, value: Int, width: Int, height: Int): CropMargins {
        val horizontal = side == CropSide.LEFT || side == CropSide.RIGHT
        val length = if (horizontal) width else height
        val others = if (horizontal) {
            (if (side == CropSide.LEFT) right else left)
        } else {
            (if (side == CropSide.TOP) bottom else top)
        }
        val min = PatternRules.MIN_SIZE - length - others
        val max = PatternRules.MAX_SIZE - length - others
        val v = value.coerceIn(min, max)
        return when (side) {
            CropSide.LEFT -> copy(left = v)
            CropSide.TOP -> copy(top = v)
            CropSide.RIGHT -> copy(right = v)
            CropSide.BOTTOM -> copy(bottom = v)
        }
    }
}
