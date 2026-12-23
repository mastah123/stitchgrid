package com.example.stitchgrid.domain.export

import com.example.stitchgrid.domain.ColorMath
import com.example.stitchgrid.domain.PaletteColor
import com.example.stitchgrid.domain.Pattern
import java.util.Locale
import kotlin.math.hypot

/** How much of one palette color a pattern uses. Backstitch length is in cell widths. */
data class ShoppingItem(
    val colorIndex: Int,
    val color: PaletteColor,
    val fullStitches: Int,
    val partialStitches: Int,
    val backstitchLength: Double,
) {
    /** "DMC 666 Bright Red" for a thread color, otherwise the hex code. */
    val label: String
        get() = if (color.code != null) {
            listOfNotNull(color.brand, color.code, color.name).joinToString(" ")
        } else {
            "#" + ColorMath.toHex(color.argb)
        }
}

object ShoppingList {

    /** One item per palette color that the pattern uses, in palette order. */
    fun build(pattern: Pattern): List<ShoppingItem> {
        val full = IntArray(pattern.palette.size)
        for (v in pattern.cells) if (v > 0 && v <= full.size) full[v - 1]++
        val partial = IntArray(pattern.palette.size)
        for (p in pattern.visiblePartials) if (p.colorIndex in partial.indices) partial[p.colorIndex]++
        val back = DoubleArray(pattern.palette.size)
        for (b in pattern.visibleBackstitches) {
            if (b.colorIndex in back.indices) back[b.colorIndex] += hypot((b.x2 - b.x1).toDouble(), (b.y2 - b.y1).toDouble())
        }
        return pattern.palette.indices
            .filter { full[it] > 0 || partial[it] > 0 || back[it] > 0.0 }
            .map { ShoppingItem(it, pattern.palette[it], full[it], partial[it], back[it]) }
    }

    /** A plain text table, ready to save or print. */
    fun toText(name: String, width: Int, height: Int, items: List<ShoppingItem>): String {
        val labelWidth = maxOf(5, items.maxOfOrNull { it.label.length } ?: 0)
        val sb = StringBuilder()
        sb.append("Shopping list: ").append(name).append(" (").append(width).append(" x ").append(height).append(" cells)\n\n")
        sb.append(pad("Sym", 4)).append(pad("Color", labelWidth + 2))
            .append(pad("Full", 8)).append(pad("Half/qtr", 10)).append("Backstitch\n")
        for (item in items) {
            sb.append(pad(item.color.symbol, 4)).append(pad(item.label, labelWidth + 2))
                .append(pad(item.fullStitches.toString(), 8)).append(pad(item.partialStitches.toString(), 10))
                .append(if (item.backstitchLength > 0) String.format(Locale.ROOT, "%.1f", item.backstitchLength) else "-")
                .append('\n')
        }
        sb.append("\nTotal full stitches: ").append(items.sumOf { it.fullStitches }).append('\n')
        sb.append("Total half/quarter stitches: ").append(items.sumOf { it.partialStitches }).append('\n')
        return sb.toString()
    }

    private fun pad(text: String, width: Int): String = text.padEnd(width)
}
