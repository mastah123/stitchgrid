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
    /** Library folder, or an empty text when the pattern is not in a folder. */
    val folder: String = "",
    /** Time spent in the tracker, in milliseconds. */
    val trackedMillis: Long = 0,
    /** The outline of the board. Cells outside it hold nothing. */
    val shape: PatternShape = PatternShape.SQUARE,
    /** Marked as a favorite in the library. */
    val favorite: Boolean = false,
    /** Short notes for rows, by row index starting at 0. */
    val rowNotes: Map<Int, String> = emptyMap(),
    /**
     * The editable layers, bottom first. Empty means one implicit layer that is [cells]. When there
     * are layers, [cells] is always their composite, so viewing, tracking and exporting keep reading
     * [cells] only.
     */
    val layers: List<Layer> = emptyList(),
) {
    /** Half and quarter stitches on visible layers: what to show, track and export. */
    val visiblePartials: List<PartialStitch> get() = Layers.visiblePartials(partials, layers)

    /** Backstitch lines on visible layers. */
    val visibleBackstitches: List<Backstitch> get() = Layers.visibleBackstitches(backstitches, layers)

    init {
        require(width in PatternRules.MIN_SIZE..PatternRules.MAX_SIZE) { "Invalid width: $width" }
        require(height in PatternRules.MIN_SIZE..PatternRules.MAX_SIZE) { "Invalid height: $height" }
        require(cells.size == width * height) { "Expected ${width * height} cells, got ${cells.size}" }
        require(progress.size == (width * height + 7) / 8) { "Progress size does not match the grid" }
        require(layers.all { it.cells.size == width * height }) { "Layer size does not match the grid" }
    }

    val cellCount: Int get() = width * height

    /** Palette index of the full stitch at ([x], [y]), or -1 when the cell has none. */
    fun colorIndexAt(x: Int, y: Int): Int = cells[y * width + x] - 1

    /** Number of cells that need stitching: a full stitch, a partial stitch, or both. */
    val stitchCount: Int get() = occupancy().count { it }

    /** One flag per cell, true when the cell has a full or partial stitch. */
    fun occupancy(): BooleanArray {
        val occupied = BooleanArray(cellCount)
        for (i in cells.indices) if (cells[i].toInt() != 0) occupied[i] = true
        for (p in partials) {
            if (p.x in 0 until width && p.y in 0 until height) occupied[p.y * width + p.x] = true
        }
        return occupied
    }

    /**
     * A copy with a new design. Progress is kept, except for cells that no longer hold a
     * stitch, so the done count never exceeds the stitch count.
     */
    fun withDesign(
        palette: List<PaletteColor>,
        cells: ShortArray,
        partials: List<PartialStitch>,
        backstitches: List<Backstitch>,
        updatedAt: Long,
        layers: List<Layer> = emptyList(),
    ): Pattern {
        val updated = Pattern(
            id = id,
            name = name,
            craftType = craftType,
            width = width,
            height = height,
            palette = palette,
            cells = cells.copyOf(),
            partials = partials,
            backstitches = backstitches,
            progress = progress.copyOf(),
            createdAt = createdAt,
            updatedAt = updatedAt,
            folder = folder,
            trackedMillis = trackedMillis,
            shape = shape,
            favorite = favorite,
            rowNotes = rowNotes,
            layers = layers.map { it.copy(cells = it.cells.copyOf()) },
        )
        val occupied = updated.occupancy()
        for (i in occupied.indices) {
            if (!occupied[i] && ProgressBits.isSet(updated.progress, i)) {
                ProgressBits.set(updated.progress, i, false)
            }
        }
        return updated
    }

    /**
     * A copy with new progress. Progress on cells without a stitch is dropped, so the done
     * count never exceeds the stitch count.
     */
    fun withProgress(progress: ByteArray, updatedAt: Long): Pattern {
        require(progress.size == this.progress.size) { "Progress size does not match the grid" }
        val updated = Pattern(
            id = id,
            name = name,
            craftType = craftType,
            width = width,
            height = height,
            palette = palette,
            cells = cells,
            partials = partials,
            backstitches = backstitches,
            progress = progress.copyOf(),
            createdAt = createdAt,
            updatedAt = updatedAt,
            folder = folder,
            trackedMillis = trackedMillis,
            shape = shape,
            favorite = favorite,
            rowNotes = rowNotes,
            layers = layers,
        )
        val occupied = updated.occupancy()
        for (i in occupied.indices) {
            if (!occupied[i] && ProgressBits.isSet(updated.progress, i)) {
                ProgressBits.set(updated.progress, i, false)
            }
        }
        return updated
    }

    val doneCount: Int get() = ProgressBits.count(progress)

    companion object {
        fun empty(
            name: String,
            craftType: CraftType,
            width: Int,
            height: Int,
            now: Long,
            shape: PatternShape = PatternShape.SQUARE,
        ): Pattern =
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
                shape = shape,
            )
    }
}
