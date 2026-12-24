package com.example.stitchgrid.data.export

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import com.example.stitchgrid.domain.export.ShoppingItem
import java.util.Locale

/** Draws one row of the color legend: swatch, symbol, name and stitch counts. */
internal object LegendDrawer {
    /** Width of a row from [x]: enough for the longest counts text. */
    const val ROW_WIDTH = 480f

    fun drawRow(canvas: Canvas, item: ShoppingItem, x: Float, y: Float, text: Paint) {
        val swatch = Paint().apply { color = item.color.argb }
        canvas.drawRect(x, y, x + 14f, y + 14f, swatch)
        val outline = Paint().apply {
            style = Paint.Style.STROKE
            color = Color.DKGRAY
            strokeWidth = 0.5f
        }
        canvas.drawRect(x, y, x + 14f, y + 14f, outline)
        text.textSize = 10f
        canvas.drawText(item.color.symbol, x + 22f, y + 11f, text)
        canvas.drawText(item.label, x + 44f, y + 11f, text)
        val counts = String.format(
            Locale.ROOT, "%d full, %d half/qtr, %.1f backstitch",
            item.fullStitches, item.partialStitches, item.backstitchLength,
        )
        canvas.drawText(counts, x + 270f, y + 11f, text)
    }
}
