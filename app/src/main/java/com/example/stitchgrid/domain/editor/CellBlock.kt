package com.example.stitchgrid.domain.editor

/** A copy of a rectangle of cells (0 = empty, otherwise palette index + 1). */
class CellBlock(val width: Int, val height: Int, val cells: ShortArray) {
    init {
        require(width > 0 && height > 0) { "Block must not be empty" }
        require(cells.size == width * height) { "Expected ${width * height} cells, got ${cells.size}" }
    }

    operator fun get(x: Int, y: Int): Short = cells[y * width + x]

    fun flippedHorizontally(): CellBlock =
        build(width, height) { x, y -> this[width - 1 - x, y] }

    fun flippedVertically(): CellBlock =
        build(width, height) { x, y -> this[x, height - 1 - y] }

    /** Turned a quarter turn clockwise; the result is [height] wide and [width] tall. */
    fun rotatedClockwise(): CellBlock =
        build(height, width) { x, y -> this[y, height - 1 - x] }

    private inline fun build(w: Int, h: Int, value: (Int, Int) -> Short): CellBlock {
        val out = ShortArray(w * h)
        for (y in 0 until h) for (x in 0 until w) out[y * w + x] = value(x, y)
        return CellBlock(w, h, out)
    }

    companion object {
        fun copyOf(cells: ShortArray, gridWidth: Int, selection: Selection): CellBlock {
            val out = ShortArray(selection.width * selection.height)
            for (y in 0 until selection.height) {
                for (x in 0 until selection.width) {
                    out[y * selection.width + x] = cells[(selection.y0 + y) * gridWidth + selection.x0 + x]
                }
            }
            return CellBlock(selection.width, selection.height, out)
        }
    }
}
