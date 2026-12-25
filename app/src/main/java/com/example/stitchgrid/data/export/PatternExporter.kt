package com.example.stitchgrid.data.export

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.net.Uri
import com.example.stitchgrid.domain.Pattern
import com.example.stitchgrid.domain.export.ChartLayout
import com.example.stitchgrid.domain.export.ExportFileName
import com.example.stitchgrid.domain.export.ExportFormat
import com.example.stitchgrid.domain.export.ExportLayout
import com.example.stitchgrid.domain.export.ExportOptions
import com.example.stitchgrid.domain.export.ExportSize
import com.example.stitchgrid.domain.export.ShoppingList
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException
import java.io.OutputStream
import java.util.Locale

/**
 * Writes a pattern as a PNG picture, a PDF chart with color legend, or a text shopping list to
 * a file the person chose (through the system file dialog, so no storage permission is needed).
 * Every function throws [IOException] when the file cannot be written.
 */
class PatternExporter(private val context: Context) {

    suspend fun writePng(pattern: Pattern, uri: Uri, options: ExportOptions) =
        withContext(Dispatchers.IO) {
            val bitmap = ChartPicture.render(pattern, options)
            try {
                open(uri).use { if (!bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)) throw IOException("PNG failed") }
            } finally {
                bitmap.recycle()
            }
        }

    suspend fun writePdf(pattern: Pattern, uri: Uri, options: ExportOptions) = withContext(Dispatchers.IO) {
        val document = PdfDocument()
        try {
            if (options.layout == ExportLayout.KNOTS) {
                writeKnotPages(document, pattern, options)
                open(uri).use { document.writeTo(it) }
                return@withContext
            }
            val items = ShoppingList.build(pattern)
            var pageNumber = 1
            fun newPage() = document.startPage(PdfDocument.PageInfo.Builder(PAGE_W, PAGE_H, pageNumber++).create())

            // Legend pages (when the title and legend are on): the first has the title, the rest only the table.
            var index = 0
            var first = true
            if (options.showTitle) do {
                val page = newPage()
                var y = MARGIN
                val text = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.BLACK }
                if (first) {
                    text.textSize = 18f
                    page.canvas.drawText(pattern.name, MARGIN, y + 14f, text)
                    text.textSize = 10f
                    page.canvas.drawText(
                        "${pattern.width} x ${pattern.height} cells, ${items.size} colors, ${pattern.stitchCount} stitches",
                        MARGIN, y + 32f, text,
                    )
                    y += 52f
                }
                val perPage = ChartLayout.fit(PAGE_H - MARGIN - y, LEGEND_ROW)
                for (item in items.drop(index).take(perPage)) {
                    LegendDrawer.drawRow(page.canvas, item, MARGIN, y, text)
                    y += LEGEND_ROW
                }
                index += perPage
                first = false
                document.finishPage(page)
            } while (index < items.size)

            // Chart pages.
            val cell = CHART_CELL
            val columns = ChartLayout.fit(PAGE_W - 2 * MARGIN - NUMBER_SPACE, cell)
            val rows = ChartLayout.fit(PAGE_H - 2 * MARGIN - NUMBER_SPACE - 14f, cell)
            val tiles = ChartLayout.tiles(pattern.width, pattern.height, columns, rows)
            val drawer = ChartDrawer(pattern, options.showSymbols, options.showGrid, options.guideEvery, options.shape)
            val label = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.DKGRAY
                textSize = 9f
            }
            tiles.forEachIndexed { i, tile ->
                val page = newPage()
                drawer.draw(page.canvas, tile, cell, MARGIN + NUMBER_SPACE, MARGIN + NUMBER_SPACE, 8f)
                page.canvas.drawText(
                    String.format(
                        Locale.ROOT, "Part %d of %d: columns %d-%d, rows %d-%d",
                        i + 1, tiles.size, tile.x0 + 1, tile.x1, tile.y0 + 1, tile.y1,
                    ),
                    MARGIN, PAGE_H - MARGIN + 6f, label,
                )
                if (options.watermark) {
                    label.textAlign = Paint.Align.RIGHT
                    page.canvas.drawText(ChartPicture.WATERMARK, PAGE_W - MARGIN, PAGE_H - MARGIN + 6f, label)
                    label.textAlign = Paint.Align.LEFT
                }
                document.finishPage(page)
            }
            open(uri).use { document.writeTo(it) }
        } finally {
            document.close()
        }
    }

    /** Writes the picture or the chart (by [ExportOptions.format]) to a temporary file for sharing or printing. */
    /** The knot chart as one tall picture cut into page-sized slices. */
    private fun writeKnotPages(document: PdfDocument, pattern: Pattern, options: ExportOptions) {
        val bitmap = KnotPicture.render(pattern, options.copy(size = ExportSize.L, shadow = false))
        try {
            val scale = (PAGE_W - 2 * MARGIN) / bitmap.width
            val sliceHeight = ((PAGE_H - 2 * MARGIN) / scale).toInt().coerceAtLeast(1)
            var top = 0
            var number = 1
            while (top < bitmap.height) {
                val bottom = minOf(top + sliceHeight, bitmap.height)
                val page = document.startPage(PdfDocument.PageInfo.Builder(PAGE_W, PAGE_H, number++).create())
                val target = android.graphics.RectF(MARGIN.toFloat(), MARGIN.toFloat(), MARGIN + bitmap.width * scale, MARGIN + (bottom - top) * scale)
                page.canvas.drawBitmap(bitmap, android.graphics.Rect(0, top, bitmap.width, bottom), target, null)
                document.finishPage(page)
                top = bottom
            }
        } finally {
            bitmap.recycle()
        }
    }

    suspend fun cacheFile(pattern: Pattern, options: ExportOptions): File {
        val pdf = options.format == ExportFormat.PDF
        val file = freshCacheFile("${ExportFileName.base(pattern.name)}.${if (pdf) "pdf" else "png"}")
        if (pdf) writePdf(pattern, Uri.fromFile(file), options) else writePng(pattern, Uri.fromFile(file), options)
        return file
    }

    private suspend fun freshCacheFile(name: String): File = withContext(Dispatchers.IO) {
        val dir = File(context.cacheDir, SHARE_DIR)
        if (!dir.exists() && !dir.mkdirs()) throw IOException("Cannot create folder")
        dir.listFiles()?.forEach { it.delete() }
        File(dir, name)
    }

    suspend fun writeText(text: String, uri: Uri) = withContext(Dispatchers.IO) {
        open(uri).use { it.write(text.toByteArray(Charsets.UTF_8)) }
    }

    private fun open(uri: Uri): OutputStream =
        context.contentResolver.openOutputStream(uri, "wt") ?: throw IOException("Cannot open file")

    private companion object {
        const val PAGE_W = 595
        const val PAGE_H = 842
        const val MARGIN = 36f
        const val NUMBER_SPACE = 22f
        const val CHART_CELL = 14f
        const val LEGEND_ROW = 18f
        const val SHARE_DIR = "share"
    }
}
