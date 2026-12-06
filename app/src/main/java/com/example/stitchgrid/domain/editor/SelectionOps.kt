package com.example.stitchgrid.domain.editor

/** Cell changes (index -> new value) plus the selection that results from them. */
class SelectionChange(val changes: Map<Int, Short>, val selection: Selection)

/** Pure calculations for selection actions. They return changes; they never touch the grid. */
object SelectionOps {

    fun clear(selection: Selection, gridWidth: Int): Map<Int, Short> {
        val changes = HashMap<Int, Short>()
        for (y in selection.y0..selection.y1) {
            for (x in selection.x0..selection.x1) changes[y * gridWidth + x] = 0
        }
        return changes
    }

    /** Writes [block] with its top-left corner at ([x], [y]). Empty block cells leave the grid alone. Clipped at the edges. */
    fun paste(block: CellBlock, x: Int, y: Int, gridWidth: Int, gridHeight: Int): Map<Int, Short> {
        val changes = HashMap<Int, Short>()
        writeBlock(changes, block, x, y, gridWidth, gridHeight)
        return changes
    }

    fun flipHorizontally(cells: ShortArray, gridWidth: Int, selection: Selection): Map<Int, Short> =
        overwrite(CellBlock.copyOf(cells, gridWidth, selection).flippedHorizontally(), selection, gridWidth)

    fun flipVertically(cells: ShortArray, gridWidth: Int, selection: Selection): Map<Int, Short> =
        overwrite(CellBlock.copyOf(cells, gridWidth, selection).flippedVertically(), selection, gridWidth)

    /** Quarter turn clockwise, keeping the top-left corner (moved back inside the grid if needed). Null when it cannot fit. */
    fun rotate(cells: ShortArray, gridWidth: Int, gridHeight: Int, selection: Selection): SelectionChange? {
        val rotated = CellBlock.copyOf(cells, gridWidth, selection).rotatedClockwise()
        if (rotated.width > gridWidth || rotated.height > gridHeight) return null
        val x = minOf(selection.x0, gridWidth - rotated.width)
        val y = minOf(selection.y0, gridHeight - rotated.height)
        val changes = HashMap(clear(selection, gridWidth))
        writeBlock(changes, rotated, x, y, gridWidth, gridHeight)
        return SelectionChange(changes, Selection(x, y, x + rotated.width - 1, y + rotated.height - 1))
    }

    /** Moves the selected cells by ([dx], [dy]), stopping at the grid edge. Null when it would not move. */
    fun move(cells: ShortArray, gridWidth: Int, gridHeight: Int, selection: Selection, dx: Int, dy: Int): SelectionChange? {
        val moveX = dx.coerceIn(-selection.x0, gridWidth - 1 - selection.x1)
        val moveY = dy.coerceIn(-selection.y0, gridHeight - 1 - selection.y1)
        if (moveX == 0 && moveY == 0) return null
        val block = CellBlock.copyOf(cells, gridWidth, selection)
        val changes = HashMap(clear(selection, gridWidth))
        writeBlock(changes, block, selection.x0 + moveX, selection.y0 + moveY, gridWidth, gridHeight)
        return SelectionChange(changes, selection.shifted(moveX, moveY))
    }

    private fun overwrite(block: CellBlock, selection: Selection, gridWidth: Int): Map<Int, Short> {
        val changes = HashMap<Int, Short>()
        for (y in 0 until block.height) {
            for (x in 0 until block.width) {
                changes[(selection.y0 + y) * gridWidth + selection.x0 + x] = block[x, y]
            }
        }
        return changes
    }

    private fun writeBlock(changes: MutableMap<Int, Short>, block: CellBlock, x: Int, y: Int, gridWidth: Int, gridHeight: Int) {
        for (by in 0 until block.height) {
            for (bx in 0 until block.width) {
                val value = block[bx, by]
                val gx = x + bx
                val gy = y + by
                if (value.toInt() == 0 || gx !in 0 until gridWidth || gy !in 0 until gridHeight) continue
                changes[gy * gridWidth + gx] = value
            }
        }
    }
}
