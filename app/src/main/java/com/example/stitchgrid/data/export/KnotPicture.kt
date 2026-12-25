package com.example.stitchgrid.data.export

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import com.example.stitchgrid.domain.Pattern
import com.example.stitchgrid.domain.export.ExportOptions
import com.example.stitchgrid.domain.export.KnotChart
import com.example.stitchgrid.domain.export.KnotChartBuilder
import com.example.stitchgrid.domain.export.KnotInstructions
import com.example.stitchgrid.domain.export.KnotKind
import com.example.stitchgrid.domain.export.KnotResult
import com.example.stitchgrid.domain.export.KnotStyle
import kotlin.math.max
import kotlin.math.min

/** Draws the friendship-bracelet knot chart of a two-color pattern, for the PNG, the PDF and the preview. */
object KnotPicture {
    private const val MARGIN_SIDE = 36f
    private const val TITLE_HEIGHT = 48f
    private const val FOOTER = 22f

    /** The chart for [pattern], or the reason there is none. */
    fun build(pattern: Pattern, style: KnotStyle, pins: Map<Int, Int> = emptyMap()): KnotResult =
        KnotChartBuilder.build(pattern.cells, pattern.width, pattern.height, style, pins) { value ->
            if (value.toInt() == 0) Color.WHITE else pattern.palette[value - 1].argb
        }

    /** The letters above the strings: A to Z, then AA, AB ... */
    fun stringLetter(index: Int): String = KnotInstructions.stringLetter(index)

    /** Draws the picture; throws when the pattern has no knot chart (see [build]). */
    fun render(pattern: Pattern, options: ExportOptions, maxSide: Int? = null): Bitmap {
        val chart = (build(pattern, options.knotStyle, options.knotPins) as? KnotResult.Ok)?.chart ?: throw IllegalStateException("No knot chart")
        return renderChart(pattern.name, chart, options, maxSide)
    }

    /** Draws an already built [chart]. */
    fun renderChart(name: String, chart: KnotChart, options: ExportOptions, maxSide: Int? = null): Bitmap {
        var spacing = max(8f, 30f * options.size.scale)
        if (maxSide != null) spacing = min(spacing, max(4f, (maxSide - 2 * MARGIN_SIDE) / chart.strings))
        val pad = if (options.shadow) 28f else 8f
        val rowHeight = spacing * 0.9f
        val header = spacing * 1.6f
        val chartW = chart.strings * spacing
        val chartH = chart.rows * rowHeight
        val title = if (options.showTitle) TITLE_HEIGHT else 0f
        val footer = if (options.watermark) FOOTER else 0f

        val width = pad * 2 + MARGIN_SIDE * 2 + chartW
        val height = pad * 2 + title + header + chartH + spacing + footer
        val bitmap = Bitmap.createBitmap(width.toInt() + 1, height.toInt() + 1, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.drawColor(if (options.shadow) 0xFFEDEDED.toInt() else Color.WHITE)
        val text = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.BLACK }

        if (options.showTitle) {
            text.textSize = 20f
            text.typeface = Typeface.DEFAULT_BOLD
            canvas.drawText(name, pad, pad + 20f, text)
            text.typeface = Typeface.DEFAULT
            text.textSize = 11f
            text.color = Color.DKGRAY
            val colors = chart.knots.map { it.argb }.distinct().size
            canvas.drawText("${chart.strings} strings, ${chart.rows} rows, $colors colors", pad, pad + 38f, text)
            text.color = Color.BLACK
        }
        val left = pad + MARGIN_SIDE
        val top = pad + title
        if (options.shadow) {
            val shadow = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.WHITE
                setShadowLayer(18f, 0f, 6f, 0x66000000)
            }
            canvas.drawRect(left, top, left + chartW, top + header + chartH + spacing, shadow)
        }
        drawChart(canvas, chart, left, top, spacing, rowHeight, header, options.showSymbols)
        if (options.watermark) {
            text.textSize = 11f
            text.color = 0x99000000.toInt()
            text.textAlign = Paint.Align.RIGHT
            canvas.drawText(ChartPicture.WATERMARK, width - pad, height - 8f, text)
        }
        return bitmap
    }

    private fun drawChart(canvas: Canvas, chart: KnotChart, left: Float, top: Float, spacing: Float, rowHeight: Float, header: Float, arrows: Boolean) {
        val text = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.DKGRAY
            textAlign = Paint.Align.CENTER
            textSize = max(7f, spacing * 0.38f)
        }
        val line = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeCap = Paint.Cap.ROUND
            strokeWidth = max(2f, spacing * 0.2f)
        }
        val fill = Paint(Paint.ANTI_ALIAS_FLAG)
        val edge = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = 0xFF333333.toInt()
            strokeWidth = max(2f, spacing * 0.08f)
        }
        val chartTop = top + header

        // String letters and their starting colors.
        for (s in 0 until chart.strings) {
            val x = left + (s + 0.5f) * spacing
            canvas.drawText(stringLetter(s), x, top + spacing * 0.5f, text)
            fill.color = chart.stringColors[s]
            canvas.drawCircle(x, top + spacing * 1.1f, spacing * 0.3f, fill)
            canvas.drawCircle(x, top + spacing * 1.1f, spacing * 0.3f, edge)
        }

        // Row numbers on both sides.
        for (r in 0 until chart.rows) {
            val y = chartTop + (r + 0.5f) * rowHeight + text.textSize * 0.35f
            canvas.drawText((r + 1).toString(), left - MARGIN_SIDE / 2f, y, text)
            canvas.drawText((r + 1).toString(), left + chart.strings * spacing + MARGIN_SIDE / 2f, y, text)
        }

        // Strings: each one is drawn from knot to knot in its own color.
        val slots = IntArray(chart.strings) { it }
        val lastX = FloatArray(chart.strings) { left + (it + 0.5f) * spacing }
        val lastY = FloatArray(chart.strings) { chartTop }
        for (k in chart.knots) {
            val cx = left + (k.slot + 1) * spacing
            val cy = chartTop + (k.row + 0.5f) * rowHeight
            for (string in intArrayOf(slots[k.slot], slots[k.slot + 1])) {
                line.color = chart.stringColors[string]
                canvas.drawLine(lastX[string], lastY[string], cx, cy, line)
                lastX[string] = cx
                lastY[string] = cy
            }
            if (k.kind.swaps) slots[k.slot] = slots[k.slot + 1].also { slots[k.slot + 1] = slots[k.slot] }
        }
        val bottom = chartTop + chart.rows * rowHeight + spacing * 0.5f
        for (slot in 0 until chart.strings) {
            val string = slots[slot]
            line.color = chart.stringColors[string]
            canvas.drawLine(lastX[string], lastY[string], left + (slot + 0.5f) * spacing, bottom, line)
        }

        // Knots on top of the strings.
        val arrow = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeCap = Paint.Cap.ROUND
            strokeWidth = max(1.5f, spacing * 0.07f)
        }
        for (k in chart.knots) {
            val cx = left + (k.slot + 1) * spacing
            val cy = chartTop + (k.row + 0.5f) * rowHeight
            fill.color = k.argb
            canvas.drawOval(cx - spacing * 0.46f, cy - rowHeight * 0.46f, cx + spacing * 0.46f, cy + rowHeight * 0.46f, fill)
            canvas.drawOval(cx - spacing * 0.46f, cy - rowHeight * 0.46f, cx + spacing * 0.46f, cy + rowHeight * 0.46f, edge)
            if (arrows && spacing >= 12f) {
                arrow.color = if (isDark(k.argb)) Color.WHITE else Color.BLACK
                drawArrow(canvas, arrow, k.kind, chart.style, cx, cy, spacing)
            }
        }
    }

    /** Alpha knots point sideways; normal knots point down to the side, and the two that keep the strings have a double shaft. */
    private fun drawArrow(canvas: Canvas, paint: Paint, kind: KnotKind, style: KnotStyle, cx: Float, cy: Float, spacing: Float) {
        val dir = if (kind.showsLeft) 1f else -1f
        val half = spacing * 0.2f
        val head = spacing * 0.12f
        val tilt = if (style == KnotStyle.NORMAL) spacing * 0.14f else 0f
        val x0 = cx - dir * half
        val x1 = cx + dir * half
        val y0 = cy - tilt
        val y1 = cy + tilt
        val double = !kind.swaps
        val offsets = if (double) floatArrayOf(-spacing * 0.07f, spacing * 0.07f) else floatArrayOf(0f)
        for (o in offsets) canvas.drawLine(x0, y0 + o, x1, y1 + o, paint)
        canvas.drawLine(x1, y1, x1 - dir * head, y1 - spacing * 0.1f - tilt * 0.3f, paint)
        canvas.drawLine(x1, y1, x1 - dir * head, y1 + spacing * 0.1f, paint)
    }

    private fun isDark(argb: Int): Boolean {
        val r = Color.red(argb)
        val g = Color.green(argb)
        val b = Color.blue(argb)
        return 0.299 * r + 0.587 * g + 0.114 * b < 140
    }
}
