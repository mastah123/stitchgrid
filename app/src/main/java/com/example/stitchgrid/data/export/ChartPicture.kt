package com.example.stitchgrid.data.export

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import com.example.stitchgrid.domain.Pattern
import com.example.stitchgrid.domain.export.ChartLayout
import com.example.stitchgrid.domain.export.ExportLayout
import com.example.stitchgrid.domain.export.ExportOptions
import com.example.stitchgrid.domain.export.ShoppingList
import kotlin.math.max
import kotlin.math.min

/**
 * Draws the picture for the PNG export and for the preview on the Export screen: the chart, and
 * with the options on, a title above, the color legend below, a soft shadow and a watermark.
 */
object ChartPicture {
    const val WATERMARK = "StitchGrid"

    private const val MARGIN_LEFT = 48f
    private const val MARGIN_TOP = 28f
    private const val NUMBER_SIZE = 12f
    private const val TITLE_HEIGHT = 56f
    private const val LEGEND_ROW = 20f
    private const val FOOTER = 22f
    private const val MAX_SHARPNESS = 3f
    private const val MAX_EXPORT_SIDE = 4000f

    /**
     * A picture of [pattern]. [maxSide] (when given) keeps the picture small by shrinking the cells,
     * which the preview uses; the PNG export passes null.
     */
    fun render(pattern: Pattern, options: ExportOptions, maxSide: Int? = null): Bitmap {
        if (options.layout == ExportLayout.KNOTS) return KnotPicture.render(pattern, options, maxSide)
        var cell = max(2f, ChartLayout.pngCellSize(pattern.width, pattern.height) * options.size.scale)
        if (maxSide != null) cell = min(cell, max(2f, (maxSide - MARGIN_LEFT) / max(pattern.width, pattern.height)))
        val pad = if (options.shadow) 28f else 8f
        val items = if (options.showTitle) ShoppingList.build(pattern) else emptyList()

        val chartW = pattern.width * cell
        val chartH = pattern.height * cell
        val width = max(pad + MARGIN_LEFT + chartW + pad, if (options.showTitle) pad * 2 + LegendDrawer.ROW_WIDTH else 0f)
        var height = pad + (if (options.showTitle) TITLE_HEIGHT else 0f) + MARGIN_TOP + chartH + pad
        if (options.showTitle && items.isNotEmpty()) height += 12f + items.size * LEGEND_ROW
        if (options.watermark) height += FOOTER

        // The saved picture is drawn bigger than the layout (text, lines and cells together), so it stays sharp when zoomed.
        val sharp = if (maxSide != null) 1f else min(MAX_SHARPNESS, MAX_EXPORT_SIDE / max(width, height)).coerceAtLeast(1f)
        val bitmap = Bitmap.createBitmap((width * sharp).toInt() + 1, (height * sharp).toInt() + 1, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.scale(sharp, sharp)
        canvas.drawColor(if (options.shadow) 0xFFEDEDED.toInt() else Color.WHITE)
        val text = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.BLACK }

        var y = pad
        if (options.showTitle) {
            text.textSize = 22f
            text.typeface = Typeface.DEFAULT_BOLD
            canvas.drawText(pattern.name, pad, y + 22f, text)
            text.typeface = Typeface.DEFAULT
            text.textSize = 11f
            text.color = Color.DKGRAY
            canvas.drawText(
                "${pattern.width} x ${pattern.height} cells, ${pattern.palette.size} colors, ${pattern.stitchCount} stitches",
                pad, y + 42f, text,
            )
            text.color = Color.BLACK
            y += TITLE_HEIGHT
        }

        val chartLeft = pad + MARGIN_LEFT
        val chartTop = y + MARGIN_TOP
        if (options.shadow) {
            val shadow = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.WHITE
                setShadowLayer(18f, 0f, 6f, 0x66000000)
            }
            canvas.drawRect(chartLeft, chartTop, chartLeft + chartW, chartTop + chartH, shadow)
        }
        val tile = ChartLayout.Tile(0, 0, pattern.width, pattern.height)
        ChartDrawer(pattern, options.showSymbols, options.showGrid, options.guideEvery, options.shape)
            .draw(canvas, tile, cell, chartLeft, chartTop, NUMBER_SIZE)
        y = chartTop + chartH + 12f

        if (options.showTitle) {
            for (item in items) {
                LegendDrawer.drawRow(canvas, item, pad, y, text)
                y += LEGEND_ROW
            }
        }
        if (options.watermark) {
            text.textSize = 11f
            text.color = 0x99000000.toInt()
            text.textAlign = Paint.Align.RIGHT
            canvas.drawText(WATERMARK, width - pad, height - 8f, text)
        }
        return bitmap
    }
}
