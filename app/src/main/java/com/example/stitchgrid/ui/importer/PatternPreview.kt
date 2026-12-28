package com.example.stitchgrid.ui.importer

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.example.stitchgrid.R
import com.example.stitchgrid.domain.imaging.ImportResult
import com.example.stitchgrid.ui.editor.drawDiamonds

/** A small picture of the pattern that will be created. Empty cells show the surface color. */
@Composable
fun PatternPreview(result: ImportResult, modifier: Modifier = Modifier, bracelet: Boolean = false) {
    val colors = remember(result) { result.palette.map { Color(it.argb) } }
    val empty = MaterialTheme.colorScheme.surfaceVariant
    val description = stringResource(R.string.import_preview_description, result.width, result.height, result.palette.size)
    Canvas(
        modifier = modifier
            .aspectRatio(if (bracelet) result.width / (0.5f * result.height + 0.5f) else result.width.toFloat() / result.height)
            .semantics { contentDescription = description },
    ) {
        val cell = size.width / result.width
        drawRect(empty, Offset.Zero, size)
        if (bracelet) {
            // The knots interlock as diamonds, like the finished strip.
            drawDiamonds(result.width, result.height, result.cells, colors, 0f, 0f, cell, empty)
            return@Canvas
        }
        for (y in 0 until result.height) {
            var x = 0
            while (x < result.width) {
                val v = result.cells[y * result.width + x].toInt()
                if (v <= 0) {
                    x++
                    continue
                }
                var end = x + 1
                while (end < result.width && result.cells[y * result.width + end].toInt() == v) end++
                drawRect(colors[v - 1], Offset(x * cell, y * cell), Size((end - x) * cell + 0.5f, cell + 0.5f))
                x = end
            }
        }
    }
}
