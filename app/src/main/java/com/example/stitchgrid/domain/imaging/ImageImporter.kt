package com.example.stitchgrid.domain.imaging

import com.example.stitchgrid.domain.PaletteColor
import com.example.stitchgrid.domain.PatternRules
import com.example.stitchgrid.domain.SymbolPool
import com.example.stitchgrid.domain.ThreadColor
import kotlin.math.max
import kotlin.math.min

/**
 * What the person chose for an import. A null [longSide] or [colorCount] means automatic.
 * With [threads] the palette is made of those thread colors (nearest match).
 */
class ImportOptions(
    val longSide: Int? = null,
    val colorCount: Int? = null,
    val threads: List<ThreadColor>? = null,
    val dither: Boolean = false,
    val removeBackground: Boolean = false,
    val backgroundTolerance: Double = DEFAULT_TOLERANCE,
    /** A fixed number of columns and rows (for example a detected pixel-art grid). Wins over [longSide]. */
    val gridSize: Pair<Int, Int>? = null,
) {
    companion object {
        const val DEFAULT_TOLERANCE = 12.0
    }
}

/** A finished pattern design: the palette and cells (0 = empty, otherwise palette index + 1). */
class ImportResult(val width: Int, val height: Int, val palette: List<PaletteColor>, val cells: ShortArray)

object ImageImporter {
    const val AUTO_LONG_SIDE = 64
    const val AUTO_COLORS = 16

    /** Turns [source] (already cropped) into a pattern design. */
    fun import(source: RgbaImage, options: ImportOptions): ImportResult {
        val (w, h) = options.gridSize?.let { (c, r) ->
            c.coerceIn(PatternRules.MIN_SIZE, PatternRules.MAX_SIZE) to r.coerceIn(PatternRules.MIN_SIZE, PatternRules.MAX_SIZE)
        } ?: ImageScaler.targetSize(
            source.width,
            source.height,
            options.longSide ?: min(AUTO_LONG_SIDE, max(source.width, source.height)),
        )
        val image = if (source.width == w && source.height == h) source else ImageScaler.scale(source, w, h)

        val background = if (options.removeBackground) BackgroundRemover.mask(image, options.backgroundTolerance) else null
        val skip = BooleanArray(w * h) { i -> !BackgroundRemover.isOpaque(image.pixels[i]) || background?.get(i) == true }

        val samples = image.pixels.filterIndexed { i, _ -> !skip[i] }.toIntArray()
        val count = (options.colorCount ?: AUTO_COLORS).coerceIn(1, SymbolPool.MAX_COLORS)
        val found = MedianCut.palette(samples, count)

        val threads = options.threads?.takeIf { it.isNotEmpty() }
        val choices: List<Pair<Int, ThreadColor?>> = if (threads != null) {
            ThreadMatcher.snap(found, threads).map { it.argb to it }
        } else {
            found.map { it to null }
        }

        val raw = PaletteMapper.map(image, choices.map { it.first }.toIntArray(), options.dither, skip)
        return compact(w, h, choices, raw)
    }

    /** Drops palette colors nothing uses, renumbers the rest and gives each a symbol. */
    private fun compact(w: Int, h: Int, choices: List<Pair<Int, ThreadColor?>>, raw: ShortArray): ImportResult {
        val newIndex = IntArray(choices.size) { -1 }
        val palette = ArrayList<PaletteColor>()
        val cells = ShortArray(raw.size)
        for (i in raw.indices) {
            val v = raw[i].toInt()
            if (v == 0) continue
            if (newIndex[v - 1] < 0) {
                val (argb, thread) = choices[v - 1]
                val symbol = SymbolPool.nextFree(palette.map { it.symbol }) ?: error("Too many colors")
                newIndex[v - 1] = palette.size
                palette.add(PaletteColor(argb, symbol, thread?.name, thread?.brand, thread?.code))
            }
            cells[i] = (newIndex[v - 1] + 1).toShort()
        }
        return ImportResult(w, h, palette, cells)
    }
}
