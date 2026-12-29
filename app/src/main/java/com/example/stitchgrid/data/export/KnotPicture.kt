package com.example.stitchgrid.data.export

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import com.example.stitchgrid.domain.Pattern
import com.example.stitchgrid.domain.export.ExportOptions
import com.example.stitchgrid.domain.export.KnotChart
import com.example.stitchgrid.domain.BraceletKinds
import com.example.stitchgrid.domain.export.KnotArrowShape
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
        KnotChartBuilder.build(
            pattern.cells, pattern.width, pattern.height, style, pins,
            BraceletKinds.pins(pattern.visiblePartials, pattern.width, pattern.height),
        ) { value ->
            if (value.toInt() == 0) Color.WHITE else pattern.palette[value - 1].argb
        }

    /** The chart the bracelet editor shows: the first style (alpha, then normal) that works. */
    fun buildLikeEditor(pattern: Pattern, pins: Map<Int, Int> = emptyMap()): KnotResult {
        var result: KnotResult = KnotResult.Failed(com.example.stitchgrid.domain.export.KnotProblem.Empty)
        for (style in KnotStyle.entries) {
            result = build(pattern, style, pins)
            if (result is KnotResult.Ok) break
        }
        return result
    }

    /** The letters above the strings: A to Z, then AA, AB ... */
    fun stringLetter(index: Int): String = KnotInstructions.stringLetter(index)

    /** Draws the picture; throws when the pattern has no knot chart (see [build]). */
    fun render(pattern: Pattern, options: ExportOptions, maxSide: Int? = null): Bitmap {
        val built = if (pattern.craftType == com.example.stitchgrid.domain.CraftType.BRACELET) buildLikeEditor(pattern, options.knotPins) else build(pattern, options.knotStyle, options.knotPins)
        val chart = (built as? KnotResult.Ok)?.chart ?: throw IllegalStateException("No knot chart")
        return renderChart(pattern.name, chart, options, maxSide)
    }

    /** Draws an already built [chart]. */
    fun renderChart(name: String, chart: KnotChart, options: ExportOptions, maxSide: Int? = null): Bitmap {
        var spacing = max(8f, 30f * options.size.scale)
        if (maxSide != null) spacing = min(spacing, max(4f, (maxSide - 2 * MARGIN_SIDE) / (chart.strings * 1.3f + 1.5f)))
        val pad = if (options.shadow) 28f else 8f
        val rowHeight = spacing * 0.9f
        val header = spacing * 1.6f
        val chartW = chart.strings * spacing
        val chartH = chart.rows * rowHeight
        val title = if (options.showTitle) TITLE_HEIGHT else 0f
        val footer = if (options.watermark) FOOTER else 0f
        // The finished look: the pattern as diamonds, cut to a long rectangle and repeated, upright beside the chart.
        val diamond = chartH / (1.5f * chart.rows)
        val stripGap = spacing * 0.8f
        val stripW = (chart.strings / 2) * diamond

        val width = pad * 2 + MARGIN_SIDE * 2 + chartW + stripGap + stripW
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
            canvas.drawRect(left, top, left + chartW + MARGIN_SIDE + stripGap + stripW, top + header + chartH + spacing, shadow)
        }
        drawChart(canvas, chart, left, top, spacing, rowHeight, header, options.showSymbols)
        drawDiamonds(canvas, chart, left + chartW + MARGIN_SIDE + stripGap, top + header, diamond)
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
        val fill = Paint(Paint.ANTI_ALIAS_FLAG)
        val edge = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = 0xFF333333.toInt()
            strokeWidth = max(2f, spacing * 0.08f)
        }
        val chartTop = top + header

        val band = spacing * 0.34f
        val outline = max(1f, spacing * 0.045f)
        val bandLine = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
        }
        val tag = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE }

        // Row numbers on both sides.
        for (r in 0 until chart.rows) {
            val y = chartTop + (r + 0.5f) * rowHeight + text.textSize * 0.35f
            canvas.drawText((r + 1).toString(), left - MARGIN_SIDE / 2f, y, text)
            canvas.drawText((r + 1).toString(), left + chart.strings * spacing + MARGIN_SIDE / 2f, y, text)
        }

        // Strings: every string is one thick band through the knots it is tied in; the two outer strings
        // swing out in the rows that have one knot fewer.
        fun slotX(slot: Int) = left + (slot + 0.5f) * spacing
        val bandTop = top + spacing * 0.9f
        val bottom = chartTop + chart.rows * rowHeight + spacing * 0.5f
        val points = Array(chart.strings) { ArrayList<Float>() }
        for (s in 0 until chart.strings) points[s].apply { add(slotX(s)); add(bandTop) }
        val slots = IntArray(chart.strings) { it }
        val byRow = chart.knots.groupBy { it.row }
        for (row in 0 until chart.rows) {
            val cy = chartTop + (row + 0.5f) * rowHeight
            if (row % 2 == 1) {
                for (slot in intArrayOf(0, chart.strings - 1)) points[slots[slot]].apply { add(slotX(slot)); add(cy) }
            }
            for (k in byRow[row].orEmpty()) {
                val cx = left + (k.slot + 1) * spacing
                for (string in intArrayOf(slots[k.slot], slots[k.slot + 1])) points[string].apply { add(cx); add(cy) }
                if (k.kind.swaps) slots[k.slot] = slots[k.slot + 1].also { slots[k.slot + 1] = slots[k.slot] }
            }
        }
        for (slot in 0 until chart.strings) points[slots[slot]].apply { add(slotX(slot)); add(bottom) }
        for (s in 0 until chart.strings) {
            val path = android.graphics.Path()
            val p = points[s]
            path.moveTo(p[0], p[1])
            for (i in 2 until p.size step 2) path.lineTo(p[i], p[i + 1])
            bandLine.strokeWidth = band + 2 * outline
            bandLine.color = 0xFF333333.toInt()
            canvas.drawPath(path, bandLine)
            bandLine.strokeWidth = band
            bandLine.color = chart.stringColors[s]
            canvas.drawPath(path, bandLine)
        }

        // String letters on tags at both ends.
        val tagW = spacing * 0.42f
        val tagH = spacing * 0.56f
        for (slot in 0 until chart.strings) {
            val x = slotX(slot)
            drawTag(canvas, x, top + spacing * 0.1f, tagW, tagH, KnotInstructions.colorLetter(chart, slot), tag, edge, text)
            drawTag(canvas, x, bottom + spacing * 0.1f, tagW, tagH, KnotInstructions.colorLetter(chart, slots[slot]), tag, edge, text)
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

    private fun drawTag(canvas: Canvas, x: Float, y: Float, halfW: Float, h: Float, letter: String, fill: Paint, edge: Paint, text: Paint) {
        val rect = android.graphics.RectF(x - halfW, y, x + halfW, y + h)
        canvas.drawRoundRect(rect, halfW, halfW, fill)
        canvas.drawRoundRect(rect, halfW, halfW, edge)
        canvas.drawText(letter, x, y + h * 0.72f, text)
    }

    /** How many times the pattern is stacked in the finished-look strip. */
    private const val STRIP_REPEATS = 3

    /** The colors of the left and right edge triangles of every odd row, from the strings that run along the edges. */
    private fun edgeColors(chart: KnotChart): Map<Int, Pair<Int, Int>> {
        val slots = IntArray(chart.strings) { it }
        val byRow = chart.knots.groupBy { it.row }
        val out = HashMap<Int, Pair<Int, Int>>()
        for (row in 0 until chart.rows) {
            if (row % 2 == 1) out[row] = chart.stringColors[slots[0]] to chart.stringColors[slots[chart.strings - 1]]
            for (k in byRow[row].orEmpty()) {
                if (k.kind.swaps) slots[k.slot] = slots[k.slot + 1].also { slots[k.slot + 1] = slots[k.slot] }
            }
        }
        return out
    }

    /**
     * The finished look: one diamond per knot, odd rows half a diamond to the right with the edge triangles at the
     * sides. The strip is cut straight at the top and the bottom, and the pattern is stacked [STRIP_REPEATS] times.
     */
    private fun drawDiamonds(canvas: Canvas, chart: KnotChart, left: Float, top: Float, size: Float) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        val edge = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = 0x66000000
            strokeWidth = 1f
        }
        val half = size / 2f
        val columns = chart.strings / 2
        val right = left + columns * size
        val firstY = top + half
        // A pattern with an odd number of rows that ends with the row it starts with joins its copies on that row.
        val firstRow = chart.knots.filter { it.row == 0 }.map { it.argb }
        val lastRow = chart.knots.filter { it.row == chart.rows - 1 }.map { it.argb }
        val period = if (chart.rows >= 3 && chart.rows % 2 == 1 && firstRow == lastRow) chart.rows - 1 else chart.rows
        val lastY = firstY + ((STRIP_REPEATS - 1) * period + chart.rows - 1) * half
        val edges = edgeColors(chart)

        fun draw(points: FloatArray, argb: Int) {
            val path = android.graphics.Path().apply {
                moveTo(points[0], points[1])
                for (i in 2 until points.size step 2) lineTo(points[i], points[i + 1])
                close()
            }
            paint.color = argb
            canvas.drawPath(path, paint)
            canvas.drawPath(path, edge)
        }

        canvas.save()
        canvas.clipRect(left, firstY, right, lastY)
        for (stack in 0 until STRIP_REPEATS) {
            val rowOffset = stack * period
            for (k in chart.knots) {
                val odd = k.row % 2 == 1
                val column = if (odd) (k.slot - 1) / 2 else k.slot / 2
                val cx = left + (column + 0.5f + if (odd) 0.5f else 0f) * size
                val cy = firstY + (rowOffset + k.row) * half
                draw(floatArrayOf(cx, cy - half, cx + half, cy, cx, cy + half, cx - half, cy), k.argb)
            }
            for ((row, colors) in edges) {
                val cy = firstY + (rowOffset + row) * half
                draw(floatArrayOf(left, cy - half, left + half, cy, left, cy + half), colors.first)
                draw(floatArrayOf(right, cy - half, right - half, cy, right, cy + half), colors.second)
            }
        }
        canvas.restore()
        // The line that completes the rectangle at the top and the bottom.
        val frame = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = 0xFF333333.toInt()
            strokeWidth = max(1.5f, size * 0.08f)
        }
        canvas.drawRect(left, firstY, right, lastY, frame)
    }

    /** The arrow of a knot: sideways for alpha, down to the side for normal; see [KnotArrowShape]. */
    private fun drawArrow(canvas: Canvas, paint: Paint, kind: KnotKind, style: KnotStyle, cx: Float, cy: Float, spacing: Float) {
        for (l in KnotArrowShape.lines(kind, true)) {
            canvas.drawLine(cx + l[0] * spacing, cy + l[1] * spacing, cx + l[2] * spacing, cy + l[3] * spacing, paint)
        }
    }

    private fun isDark(argb: Int): Boolean {
        val r = Color.red(argb)
        val g = Color.green(argb)
        val b = Color.blue(argb)
        return 0.299 * r + 0.587 * g + 0.114 * b < 140
    }
}
