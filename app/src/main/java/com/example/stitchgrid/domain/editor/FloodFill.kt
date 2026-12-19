package com.example.stitchgrid.domain.editor

object FloodFill {

    /**
     * Cell indices of the 4-connected region around ([x], [y]) that has the same value as that
     * cell. Returns an empty array when the cell already holds [newValue], so filling is a no-op.
     * The caller must pass a point inside the grid. When [allowed] is given, cells it rejects are
     * never part of the region (used to keep fills inside the board shape).
     */
    fun region(
        cells: ShortArray,
        width: Int,
        height: Int,
        x: Int,
        y: Int,
        newValue: Short,
        allowed: ((x: Int, y: Int) -> Boolean)? = null,
    ): IntArray {
        val start = y * width + x
        val target = cells[start]
        if (target == newValue) return IntArray(0)

        val visited = BooleanArray(width * height)
        val stack = IntArray(width * height)
        val result = IntArray(width * height)
        var stackSize = 0
        var count = 0

        fun open(index: Int): Boolean =
            !visited[index] && cells[index] == target && (allowed == null || allowed(index % width, index / width))

        stack[stackSize++] = start
        visited[start] = true
        while (stackSize > 0) {
            val i = stack[--stackSize]
            result[count++] = i
            val cx = i % width
            val cy = i / width
            if (cx > 0 && open(i - 1)) {
                visited[i - 1] = true
                stack[stackSize++] = i - 1
            }
            if (cx < width - 1 && open(i + 1)) {
                visited[i + 1] = true
                stack[stackSize++] = i + 1
            }
            if (cy > 0 && open(i - width)) {
                visited[i - width] = true
                stack[stackSize++] = i - width
            }
            if (cy < height - 1 && open(i + width)) {
                visited[i + width] = true
                stack[stackSize++] = i + width
            }
        }
        return result.copyOf(count)
    }
}
