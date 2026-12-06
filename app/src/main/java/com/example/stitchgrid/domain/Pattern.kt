package com.example.stitchgrid.domain

/**
 * A pixel pattern.
 *
 * - [cells] has one entry per grid cell, row by row. 0 means empty, otherwise the value is
 *   (palette index + 1) of the full stitch in that cell.
 * - [partials] holds half and quarter stitches (sparse).
 * - [backstitches] holds lines between grid corners (sparse).
 * - [progress] has one bit per cell, set when the cell is ticked off in view mode.
 */
class Pattern(
    val id: Long,
    val name: String,
    val craftType: CraftType,
    val width: Int,
    val height: Int,
    val palette: List<PaletteColor>,
    val cells: ShortArray,
    val partials: List<PartialStitch>,
    val backstitches: List<Backstitch>,
    val progress: ByteArray,
    val createdAt: Long,
    val updatedAt: Long,
) {
    init {
        require(width in PatternRules.MIN_SIZE..PatternRules.MAX_SIZE) { "Invalid width: $width" }
        require(height in PatternRules.MIN_SIZE..PatternRules.MAX_SIZE) { "Invalid height: $height" }
        require(cells.size == width * height) { "Expected ${width * height} cells, got ${cells.size}" }
        require(progress.size == (width * height + 7) / 8) { "Progress size does not match the grid" }
    }

    val cellCount: Int get() = width * height

    /** Palette index of the full stitch at ([x], [y]), or -1 when the cell has none. */
    fun colorIndexAt(x: Int, y: Int): Int = cells[y * width + x] - 1

    /** Number of cells that need stitching: a full stitch, a partial stitch, or both. */
    val stitchCount: Int
        get() {
            val occupied = BooleanArray(cellCount)
            for (i in cells.indices) if (cells[i].toInt() != 0) occupied[i] = true
            for (p in partials) {
                if (p.x in 0 until width && p.y in 0 until height) occupied[p.y * width + p.x] = true
            }
            return occupied.count { it }
        }

    val doneCount: Int get() = ProgressBits.count(progress)

    companion object {
        fun empty(name: String, craftType: CraftType, width: Int, height: Int, now: Long): Pattern =
            Pattern(
                id = 0,
                name = name,
                craftType = craftType,
                width = width,
                height = height,
                palette = emptyList(),
                cells = ShortArray(width * height),
                partials = emptyList(),
                backstitches = emptyList(),
                progress = ProgressBits.create(width * height),
                createdAt = now,
                updatedAt = now,
            )
    }
}
