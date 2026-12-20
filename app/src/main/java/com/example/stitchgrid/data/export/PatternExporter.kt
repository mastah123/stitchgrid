package com.example.stitchgrid.data.export

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.net.Uri
import com.example.stitchgrid.domain.Pattern
import com.example.stitchgrid.domain.export.ChartLayout
import com.example.stitchgrid.domain.export.ExportFileName
import com.example.stitchgrid.domain.export.ShoppingItem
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

    suspend fun writePng(pattern: Pattern, uri: Uri, showSymbols: Boolean, showGrid: Boolean) =
        withContext(Dispatchers.IO) {
            val cell = ChartLayout.pngCellSize(pattern.width, pattern.height).toFloat()
            val marginLeft = 48f
            val marginTop = 28f
            val bitmap = Bitmap.createBitmap(
                (marginLeft + pattern.width * cell + 8f).toInt(),
                (marginTop + pattern.height * cell + 8f).toInt(),
                Bitmap.Config.ARGB_8888,
            )
            try {
                val canvas = Canvas(bitmap)
                canvas.drawColor(Color.WHITE)
                val tile = ChartLayout.Tile(0, 0, pattern.width, pattern.height)
                ChartDrawer(pattern, showSymbols, showGrid).draw(canvas, tile, cell, marginLeft, marginTop, 12f)
                open(uri).use { if (!bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)) throw IOException("PNG failed") }
            } finally {
                bitmap.recycle()
            }
        }

    suspend fun writePdf(pattern: Pattern, uri: Uri) = withContext(Dispatchers.IO) {
        val document = PdfDocument()
        try {
            val items = ShoppingList.build(pattern)
            var pageNumber = 1
            fun newPage() = document.startPage(PdfDocument.PageInfo.Builder(PAGE_W, PAGE_H, pageNumber++).create())

            // Legend pages: the first has the title, the rest only the table.
            var index = 0
            var first = true
            do {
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
                    drawLegendRow(page.canvas, item, y, text)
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
            val drawer = ChartDrawer(pattern, showSymbols = true, showGrid = true)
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
                document.finishPage(page)
            }
            open(uri).use { document.writeTo(it) }
        } finally {
            document.close()
        }
    }

    /** Writes the picture to a temporary file for sharing. The file is replaced by the next share. */
    suspend fun cachePng(pattern: Pattern, showSymbols: Boolean, showGrid: Boolean): File {
        val file = freshCacheFile("${ExportFileName.base(pattern.name)}.png")
        writePng(pattern, Uri.fromFile(file), showSymbols, showGrid)
        return file
    }

    /** Writes the PDF chart to a temporary file for sharing or printing. */
    suspend fun cachePdf(pattern: Pattern): File {
        val file = freshCacheFile("${ExportFileName.base(pattern.name)}.pdf")
        writePdf(pattern, Uri.fromFile(file))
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

    private fun drawLegendRow(canvas: Canvas, item: ShoppingItem, y: Float, text: Paint) {
        val swatch = Paint().apply { color = item.color.argb }
        canvas.drawRect(MARGIN, y, MARGIN + 14f, y + 14f, swatch)
        val outline = Paint().apply {
            style = Paint.Style.STROKE
            color = Color.DKGRAY
            strokeWidth = 0.5f
        }
        canvas.drawRect(MARGIN, y, MARGIN + 14f, y + 14f, outline)
        text.textSize = 10f
        canvas.drawText(item.color.symbol, MARGIN + 22f, y + 11f, text)
        canvas.drawText(item.label, MARGIN + 44f, y + 11f, text)
        val counts = String.format(
            Locale.ROOT, "%d full, %d half/qtr, %.1f backstitch",
            item.fullStitches, item.partialStitches, item.backstitchLength,
        )
        canvas.drawText(counts, MARGIN + 270f, y + 11f, text)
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
