package com.example.stitchgrid.domain.export

enum class ExportFormat { PNG, PDF }

/** Picture size: how large each cell is drawn in a PNG compared with the largest size. */
enum class ExportSize(val scale: Float) { L(1f), M(0.6f), S(0.35f) }

/** What the export draws: the pattern as a chart of cells, or as a friendship-bracelet knot chart. */
enum class ExportLayout { PIXELS, KNOTS }

/** How each cell is drawn in the chart. */
enum class ExportShape { BOX, CROSS, BEAD }

/** Everything the person can choose for the picture or chart. */
data class ExportOptions(
    val format: ExportFormat = ExportFormat.PNG,
    val size: ExportSize = ExportSize.L,
    val showGrid: Boolean = true,
    /** A bolder grid line every this many cells; 0 for none. One of [GUIDE_CHOICES]. */
    val guideEvery: Int = 10,
    val showSymbols: Boolean = true,
    /** Adds the pattern name on top and the color legend with counts below. */
    val showTitle: Boolean = true,
    val watermark: Boolean = false,
    val shadow: Boolean = false,
    val shape: ExportShape = ExportShape.BOX,
    val layout: ExportLayout = ExportLayout.PIXELS,
    val knotStyle: KnotStyle = KnotStyle.ALPHA,
    /** Strings whose starting color is fixed in a knot chart: string number from 0 to color. Not saved in presets. */
    val knotPins: Map<Int, Int> = emptyMap(),
) {
    /** One line of text that [decode] reads back. */
    fun encode(): String = listOf(
        format.name, size.name, showGrid, guideEvery, showSymbols, showTitle, watermark, shadow, shape.name, layout.name, knotStyle.name,
    ).joinToString("|")

    companion object {
        val GUIDE_CHOICES = listOf(0, 5, 10)

        /** The options in [text] made by [encode], or null when it is not valid. */
        fun decode(text: String): ExportOptions? {
            val p = text.split('|')
            if (p.size !in 8..11) return null
            val format = ExportFormat.entries.firstOrNull { it.name == p[0] } ?: return null
            val size = ExportSize.entries.firstOrNull { it.name == p[1] } ?: return null
            val guide = p[3].toIntOrNull()?.takeIf { it in GUIDE_CHOICES } ?: return null
            val flags = listOf(p[2], p[4], p[5], p[6], p[7]).map { it.toBooleanStrictOrNull() ?: return null }
            // Presets saved before shapes existed have 8 parts and keep the box.
            val shape = if (p.size >= 9) ExportShape.entries.firstOrNull { it.name == p[8] } ?: return null else ExportShape.BOX
            val knotStyle = if (p.size == 11) KnotStyle.entries.firstOrNull { it.name == p[10] } ?: return null else KnotStyle.ALPHA
            val layout = if (p.size >= 10) ExportLayout.entries.firstOrNull { it.name == p[9] } ?: return null else ExportLayout.PIXELS
            return ExportOptions(format, size, flags[0], guide, flags[1], flags[2], flags[3], flags[4], shape, layout, knotStyle)
        }
    }
}

/** A named set of options. */
data class ExportPreset(val name: String, val options: ExportOptions)

/** Reads and writes the list of presets as text (one preset per line). */
object ExportPresets {
    const val MAX_PRESETS = 12
    const val MAX_NAME = 24
    private const val SEPARATOR = '\u0001'

    /** The name without line breaks or control characters, trimmed and cut to [MAX_NAME]; null if empty. */
    fun cleanName(raw: String): String? =
        raw.filter { it >= ' ' && it != SEPARATOR }.trim().take(MAX_NAME).trim().ifEmpty { null }

    /** [presets] with [preset] added, or replacing the one of the same name. Null when the list is full. */
    fun with(presets: List<ExportPreset>, preset: ExportPreset): List<ExportPreset>? {
        val index = presets.indexOfFirst { it.name.equals(preset.name, ignoreCase = true) }
        return when {
            index >= 0 -> presets.toMutableList().also { it[index] = preset }
            presets.size >= MAX_PRESETS -> null
            else -> presets + preset
        }
    }

    fun encode(presets: List<ExportPreset>): String =
        presets.joinToString("\n") { "${it.name}$SEPARATOR${it.options.encode()}" }

    /** Presets in [text]; lines that are not valid are skipped. */
    fun decode(text: String?): List<ExportPreset> {
        if (text.isNullOrEmpty()) return emptyList()
        return text.lines().mapNotNull { line ->
            val at = line.indexOf(SEPARATOR)
            if (at <= 0) return@mapNotNull null
            val name = cleanName(line.substring(0, at)) ?: return@mapNotNull null
            val options = ExportOptions.decode(line.substring(at + 1)) ?: return@mapNotNull null
            ExportPreset(name, options)
        }.take(MAX_PRESETS)
    }
}

/** Keeps the presets between runs. */
interface ExportPresetStore {
    fun load(): List<ExportPreset>
    fun save(presets: List<ExportPreset>)
}
