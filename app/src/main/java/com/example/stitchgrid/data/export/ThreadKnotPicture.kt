package com.example.stitchgrid.data.export

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import com.example.stitchgrid.domain.Pattern
import com.example.stitchgrid.domain.export.ExportOptions
import com.example.stitchgrid.domain.export.ThreadKnotChart
import com.example.stitchgrid.domain.export.ThreadKnots
import kotlin.math.max
import kotlin.math.min

/** Draws the straight-grid knot chart of a pattern: knots with arrows, the threads between them, and the thread letters. */
object ThreadKnotPicture {
    private const val TITLE_HEIGHT = 48f
    private const val FOOTER = 22f
    private const val MAX_SHARPNESS = 3f
    private const val ROW_RATIO = 1.1f
    private const val MAX_SIDE = 4000f
    private const val OUTLINE = 0xFF333333.toInt()

    /** The chart for [pattern], or null when it has no colored cell. */
    fun build(pattern: Pattern): ThreadKnotChart? =
        ThreadKnots.build(pattern.cells, pattern.width, pattern.height) { v ->
            if (v > 0 && v <= pattern.palette.size) pattern.palette[v - 1].argb or 0xFF000000.toInt() else Color.WHITE
        }

    fun render(pattern: Pattern, options: ExportOptions, maxSide: Int? = null): Bitmap {
        val chart = build(pattern) ?: throw IllegalStateException("No knot chart")
        return renderChart(pattern.name, chart, options, maxSide)
    }

    fun renderChart(name: String, chart: ThreadKnotChart, options: ExportOptions, maxSide: Int? = null): Bitmap {
        var s = max(8f, 30f * options.size.scale)
        val side = 2.6f
        if (maxSide != null) s = min(s, max(4f, maxSide / (chart.width + side)))
        val pad = if (options.shadow) 28f else 8f
        val title = if (options.showTitle) TITLE_HEIGHT else 0f
        val footer = if (options.watermark) FOOTER else 0f
        val margin = s * 1.3f
        val chartW = chart.width * s
        val chartH = chart.rows * s * ROW_RATIO
        val tail = s * 0.8f
        val width = pad * 2 + margin * 2 + chartW
        val height = pad * 2 + title + tail * 2 + chartH + footer
        val sharp = if (maxSide != null) 1f else min(MAX_SHARPNESS, MAX_SIDE / max(width, height)).coerceAtLeast(1f)
        val bitmap = Bitmap.createBitmap((width * sharp).toInt() + 1, (height * sharp).toInt() + 1, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.scale(sharp, sharp)
        canvas.drawColor(if (options.shadow) 0xFFEDEDED.toInt() else Color.WHITE)
        val text = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.BLACK }

        if (options.showTitle) {
            text.textSize = 20f
            text.typeface = Typeface.DEFAULT_BOLD
            canvas.drawText(name, pad, pad + 20f, text)
            text.typeface = Typeface.DEFAULT
            text.textSize = 11f
            text.color = Color.DKGRAY
            canvas.drawText("${chart.width} x ${chart.rows}, ${chart.colors.size} colors", pad, pad + 38f, text)
            text.color = Color.BLACK
        }
        val left = pad + margin
        val top = pad + title + tail
        if (options.shadow) {
            val shadow = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.WHITE
                setShadowLayer(18f, 0f, 6f, 0x66000000)
            }
            canvas.drawRect(pad, pad + title, pad + 2 * margin + chartW, top + chartH + tail, shadow)
        }
        drawChart(canvas, chart, left, top, s, tail, options.showSymbols)
        if (options.watermark) {
            text.textSize = 11f
            text.color = 0x99000000.toInt()
            text.textAlign = Paint.Align.RIGHT
            canvas.drawText(ChartPicture.WATERMARK, width - pad, height - 8f, text)
        }
        return bitmap
    }

    private fun drawChart(canvas: Canvas, chart: ThreadKnotChart, left: Float, top: Float, s: Float, tail: Float, arrows: Boolean) {
        fun cx(column: Int) = left + (column + 0.5f) * s
        val rh = s * ROW_RATIO
        fun cy(row: Int) = top + (row + 0.5f) * rh
        val outline = max(1f, s * 0.045f)
        val band = s * 0.3f
        val line = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
        }
        fun stroke(path: Path, argb: Int, widthPx: Float) {
            line.strokeWidth = widthPx + 2 * outline
            line.color = OUTLINE
            canvas.drawPath(path, line)
            line.strokeWidth = widthPx
            line.color = argb
            canvas.drawPath(path, line)
        }

        // The hanging strings, one under every column.
        val tube = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE }
        val tubeEdge = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = 0xFFAAAAAA.toInt()
            strokeWidth = max(1f, s * 0.04f)
        }
        for (c in 0 until chart.width) {
            val rect = RectF(cx(c) - s * 0.15f, top - tail, cx(c) + s * 0.15f, top + chart.rows * rh + tail)
            canvas.drawRoundRect(rect, s * 0.15f, s * 0.15f, tube)
            canvas.drawRoundRect(rect, s * 0.15f, s * 0.15f, tubeEdge)
        }

        // Thin rails between the knots of a row.
        val rail = max(1.5f, s * 0.14f)
        for (row in 0 until chart.rows) {
            val path = Path().apply { moveTo(cx(0), cy(row)); lineTo(cx(chart.width - 1), cy(row)) }
            line.strokeWidth = rail + 2 * max(1f, s * 0.035f)
            line.color = 0xFF777777.toInt()
            canvas.drawPath(path, line)
            line.strokeWidth = rail
            line.color = Color.WHITE
            canvas.drawPath(path, line)
        }

        // The threads going from the end of a run to the start of its next run.
        for (link in chart.links) {
            val path = Path().apply {
                moveTo(cx(link.fromColumn), cy(link.fromRow))
                lineTo(cx(link.toColumn), cy(link.toRow))
            }
            stroke(path, chart.colors[link.thread], band * 0.85f)
        }

        // Where a thread comes in or leaves: a stub at the edge of the row with the thread letter.
        val tag = Paint(Paint.ANTI_ALIAS_FLAG)
        val tagText = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textAlign = Paint.Align.CENTER
            textSize = max(7f, s * 0.36f)
            typeface = Typeface.DEFAULT_BOLD
        }
        for (label in chart.labels) {
            val y = cy(label.row)
            val inner = if (label.atRight) cx(chart.width - 1) else cx(0)
            val outer = if (label.atRight) left + chart.width * s + s * 1.1f else left - s * 1.1f
            val argb = chart.colors[label.thread]
            stroke(Path().apply { moveTo(inner, y); lineTo(outer, y) }, argb, band)
            val rect = RectF(outer - s * 0.3f, y - s * 0.3f, outer + s * 0.3f, y + s * 0.3f)
            tag.color = argb
            canvas.drawRoundRect(rect, s * 0.3f, s * 0.3f, tag)
            tubeEdge.color = OUTLINE
            canvas.drawRoundRect(rect, s * 0.3f, s * 0.3f, tubeEdge)
            tubeEdge.color = 0xFFAAAAAA.toInt()
            tagText.color = if (isDark(argb)) Color.WHITE else Color.BLACK
            canvas.drawText(chart.letter(label.thread), outer, y + tagText.textSize * 0.35f, tagText)
        }

        // The knots, with an arrow showing which way the row is tied.
        val fill = Paint(Paint.ANTI_ALIAS_FLAG)
        val edge = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = OUTLINE
            strokeWidth = max(1.5f, s * 0.06f)
        }
        val arrow = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeCap = Paint.Cap.ROUND
            strokeWidth = max(1.5f, s * 0.07f)
        }
        for (row in 0 until chart.rows) {
            val d = if (chart.rightwards(row)) 1f else -1f
            for (c in 0 until chart.width) {
                val x = cx(c)
                val y = cy(row)
                val argb = chart.argbAt(row, c)
                val oval = RectF(x - s * 0.34f, y - rh * 0.42f, x + s * 0.34f, y + rh * 0.42f)
                fill.color = argb
                canvas.drawOval(oval, fill)
                canvas.drawOval(oval, edge)
                if (arrows && s >= 12f) {
                    arrow.color = if (isDark(argb)) Color.WHITE else Color.BLACK
                    val tip = x + d * s * 0.22f
                    canvas.drawLine(x - d * s * 0.22f, y, tip, y, arrow)
                    canvas.drawLine(tip, y, tip - d * s * 0.13f, y - s * 0.13f, arrow)
                    canvas.drawLine(tip, y, tip - d * s * 0.13f, y + s * 0.13f, arrow)
                }
            }
        }
    }

    private fun isDark(argb: Int): Boolean =
        0.299 * Color.red(argb) + 0.587 * Color.green(argb) + 0.114 * Color.blue(argb) < 140
}
