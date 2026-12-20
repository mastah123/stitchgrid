package com.example.stitchgrid.domain

/**
 * A copy of this pattern with a new grid size. Old content keeps its place relative to the
 * anchors; what falls outside the new grid is removed. Progress, partial stitches and
 * backstitches move with the content.
 */
fun Pattern.resized(
    newWidth: Int,
    newHeight: Int,
    anchorX: Anchor,
    anchorY: Anchor,
    updatedAt: Long,
): Pattern {
    val offX = anchorX.offset(width, newWidth)
    val offY = anchorY.offset(height, newHeight)

    val newCells = ShortArray(newWidth * newHeight)
    val newProgress = ProgressBits.create(newWidth * newHeight)
    for (y in 0 until height) {
        val ny = y + offY
        if (ny !in 0 until newHeight) continue
        for (x in 0 until width) {
            val nx = x + offX
            if (nx !in 0 until newWidth) continue
            newCells[ny * newWidth + nx] = cells[y * width + x]
            if (ProgressBits.isSet(progress, y * width + x)) ProgressBits.set(newProgress, ny * newWidth + nx, true)
        }
    }

    // Cells that end up outside the board shape lose their stitches and progress.
    for (y in 0 until newHeight) {
        for (x in 0 until newWidth) {
            if (!shape.contains(newWidth, newHeight, x, y)) {
                newCells[y * newWidth + x] = 0
                ProgressBits.set(newProgress, y * newWidth + x, false)
            }
        }
    }

    val newPartials = partials
        .map { it.copy(x = it.x + offX, y = it.y + offY) }
        .filter { it.x in 0 until newWidth && it.y in 0 until newHeight }
    val newBackstitches = backstitches
        .map { it.copy(x1 = it.x1 + offX, y1 = it.y1 + offY, x2 = it.x2 + offX, y2 = it.y2 + offY) }
        .filter {
            it.x1 in 0..newWidth && it.x2 in 0..newWidth && it.y1 in 0..newHeight && it.y2 in 0..newHeight
        }

    return Pattern(
        id = id,
        name = name,
        craftType = craftType,
        width = newWidth,
        height = newHeight,
        palette = palette,
        cells = newCells,
        partials = newPartials,
        backstitches = newBackstitches,
        progress = newProgress,
        createdAt = createdAt,
        updatedAt = updatedAt,
        folder = folder,
        trackedMillis = trackedMillis,
        shape = shape,
        favorite = favorite,
        rowNotes = com.example.stitchgrid.domain.tracking.RowNotes.shifted(rowNotes, offY, newHeight),
    )
}
