package com.example.stitchgrid.domain.editor

/** Cell changes (index -> new value) plus the selection that results from them. */
class SelectionChange(val changes: Map<Int, Short>, val selection: Selection)

/** Pure calculations for selection actions. They return changes; they never touch the grid. */
object SelectionOps {

    /** Empties every selected cell. */
    fun clear(selection: Selection, gridWidth: Int): Map<Int, Short> {
        val changes = HashMap<Int, Short>()
        for (y in selection.y0..selection.y1) {
            for (x in selection.x0..selection.x1) {
                if (selection.contains(x, y)) changes[y * gridWidth + x] = 0
            }
        }
        return changes
    }

    /** Writes [block] with its top-left corner at ([x], [y]). Empty block cells leave the grid alone. Clipped at the edges. */
    fun paste(block: CellBlock, x: Int, y: Int, gridWidth: Int, gridHeight: Int): Map<Int, Short> {
        val changes = HashMap<Int, Short>()
        writeBlock(changes, block, x, y, gridWidth, gridHeight)
        return changes
    }

    /** Flips the selected cells left to right inside their rectangle. A region's shape flips with them. */
    fun flipHorizontally(cells: ShortArray, gridWidth: Int, gridHeight: Int, selection: Selection): SelectionChange =
        flip(cells, gridWidth, gridHeight, selection) { it.flippedHorizontally() }

    fun flipVertically(cells: ShortArray, gridWidth: Int, gridHeight: Int, selection: Selection): SelectionChange =
        flip(cells, gridWidth, gridHeight, selection) { it.flippedVertically() }

    private fun flip(
        cells: ShortArray,
        gridWidth: Int,
        gridHeight: Int,
        selection: Selection,
        transform: (CellBlock) -> CellBlock,
    ): SelectionChange {
        if (selection.mask == null) {
            return SelectionChange(overwrite(transform(CellBlock.copyOf(cells, gridWidth, selection)), selection, gridWidth), selection)
        }
        val block = transform(maskedBlock(cells, gridWidth, selection))
        val mask = transform(maskBlock(selection))
        val changes = HashMap(clear(selection, gridWidth))
        writeBlock(changes, block, selection.x0, selection.y0, gridWidth, gridHeight)
        return SelectionChange(changes, selection.withMask(maskOf(mask)))
    }

    /** Quarter turn clockwise, keeping the top-left corner (moved back inside the grid if needed). Null when it cannot fit. */
    fun rotate(cells: ShortArray, gridWidth: Int, gridHeight: Int, selection: Selection): SelectionChange? {
        val rotated = maskedBlock(cells, gridWidth, selection).rotatedClockwise()
        if (rotated.width > gridWidth || rotated.height > gridHeight) return null
        val x = minOf(selection.x0, gridWidth - rotated.width)
        val y = minOf(selection.y0, gridHeight - rotated.height)
        val mask = if (selection.mask == null) null else maskOf(maskBlock(selection).rotatedClockwise())
        val changes = HashMap(clear(selection, gridWidth))
        writeBlock(changes, rotated, x, y, gridWidth, gridHeight)
        return SelectionChange(changes, Selection(x, y, x + rotated.width - 1, y + rotated.height - 1, mask))
    }

    /** Moves the selected cells by ([dx], [dy]), stopping at the grid edge. Null when it would not move. */
    fun move(cells: ShortArray, gridWidth: Int, gridHeight: Int, selection: Selection, dx: Int, dy: Int): SelectionChange? {
        val moveX = dx.coerceIn(-selection.x0, gridWidth - 1 - selection.x1)
        val moveY = dy.coerceIn(-selection.y0, gridHeight - 1 - selection.y1)
        if (moveX == 0 && moveY == 0) return null
        val block = maskedBlock(cells, gridWidth, selection)
        val changes = HashMap(clear(selection, gridWidth))
        writeBlock(changes, block, selection.x0 + moveX, selection.y0 + moveY, gridWidth, gridHeight)
        return SelectionChange(changes, selection.shifted(moveX, moveY))
    }

    /** The rectangle's cells with everything outside a region's mask emptied. */
    fun maskedBlock(cells: ShortArray, gridWidth: Int, selection: Selection): CellBlock {
        val block = CellBlock.copyOf(cells, gridWidth, selection)
        val mask = selection.mask ?: return block
        return CellBlock(block.width, block.height, ShortArray(mask.size) { if (mask[it]) block.cells[it] else 0 })
    }

    private fun maskBlock(selection: Selection): CellBlock {
        val mask = selection.mask
        return CellBlock(selection.width, selection.height, ShortArray(selection.width * selection.height) { if (mask == null || mask[it]) 1 else 0 })
    }

    private fun maskOf(block: CellBlock): BooleanArray = BooleanArray(block.cells.size) { block.cells[it].toInt() != 0 }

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
