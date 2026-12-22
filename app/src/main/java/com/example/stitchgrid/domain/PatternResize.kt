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
    return reshaped(newWidth, newHeight, anchorX.offset(width, newWidth), anchorY.offset(height, newHeight), updatedAt)
}

/**
 * A copy of this pattern with the edges moved by [margins]: positive values add empty rows or
 * columns, negative values remove them. Content, progress, partials, backstitches and row notes
 * keep their place relative to the pattern.
 */
fun Pattern.cropped(margins: CropMargins, updatedAt: Long): Pattern =
    reshaped(margins.newWidth(width), margins.newHeight(height), margins.left, margins.top, updatedAt)

/** Moves all content by ([offX], [offY]) into a grid of the new size; what falls outside is dropped. */
private fun Pattern.reshaped(newWidth: Int, newHeight: Int, offX: Int, offY: Int, updatedAt: Long): Pattern {
    val newProgress = ProgressBits.create(newWidth * newHeight)
    for (y in 0 until height) {
        val ny = y + offY
        if (ny !in 0 until newHeight) continue
        for (x in 0 until width) {
            val nx = x + offX
            if (nx !in 0 until newWidth) continue
            if (ProgressBits.isSet(progress, y * width + x)) ProgressBits.set(newProgress, ny * newWidth + nx, true)
        }
    }
    val newCells = moveCells(cells, newWidth, newHeight, offX, offY)
    val newLayers = layers.map { it.copy(cells = moveCells(it.cells, newWidth, newHeight, offX, offY)) }

    // Cells that end up outside the board shape lose their progress.
    for (y in 0 until newHeight) {
        for (x in 0 until newWidth) {
            if (!shape.contains(newWidth, newHeight, x, y)) ProgressBits.set(newProgress, y * newWidth + x, false)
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
        layers = newLayers,
        rowNotes = com.example.stitchgrid.domain.tracking.RowNotes.shifted(rowNotes, offY, newHeight),
    )
}

/** Copies [source] into a grid of the new size, moved by ([offX], [offY]); cells outside the board shape are emptied. */
private fun Pattern.moveCells(source: ShortArray, newWidth: Int, newHeight: Int, offX: Int, offY: Int): ShortArray {
    val result = ShortArray(newWidth * newHeight)
    for (y in 0 until height) {
        val ny = y + offY
        if (ny !in 0 until newHeight) continue
        for (x in 0 until width) {
            val nx = x + offX
            if (nx !in 0 until newWidth) continue
            if (shape.contains(newWidth, newHeight, nx, ny)) result[ny * newWidth + nx] = source[y * width + x]
        }
    }
    return result
}
