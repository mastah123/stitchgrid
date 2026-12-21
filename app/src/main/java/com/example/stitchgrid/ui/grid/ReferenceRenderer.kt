package com.example.stitchgrid.ui.grid

import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import com.example.stitchgrid.domain.reference.ReferenceLayout
import com.example.stitchgrid.domain.reference.ReferenceSettings
import kotlin.math.roundToInt

/** Draws the reference picture over the grid area, faded by the chosen strength. */
fun DrawScope.drawReference(
    viewport: Viewport,
    gridWidth: Int,
    gridHeight: Int,
    image: ImageBitmap,
    settings: ReferenceSettings,
) {
    val box = ReferenceLayout.place(gridWidth, gridHeight, image.width, image.height, settings.stretch)
    val cell = viewport.cellPx
    drawImage(
        image = image,
        dstOffset = IntOffset(
            (viewport.offset.x + box.x * cell).roundToInt(),
            (viewport.offset.y + box.y * cell).roundToInt(),
        ),
        dstSize = IntSize(
            (box.width * cell).roundToInt().coerceAtLeast(1),
            (box.height * cell).roundToInt().coerceAtLeast(1),
        ),
        alpha = settings.opacityPercent / 100f,
    )
}
