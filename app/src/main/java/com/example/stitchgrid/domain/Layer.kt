package com.example.stitchgrid.domain

/**
 * One layer of stitches. All layers share the pattern's palette and grid size. [cells] use the
 * same coding as [Pattern.cells]: 0 is empty, otherwise palette index + 1.
 */
class Layer(
    val name: String,
    val visible: Boolean = true,
    val locked: Boolean = false,
    val cells: ShortArray,
) {
    fun copy(
        name: String = this.name,
        visible: Boolean = this.visible,
        locked: Boolean = this.locked,
        cells: ShortArray = this.cells,
    ): Layer = Layer(name, visible, locked, cells)
}

/** Rules for stacks of layers. The first layer is the bottom one. */
object Layers {
    /** The half and quarter stitches on visible layers. Without layers everything is visible. */
    fun visiblePartials(partials: List<PartialStitch>, layers: List<Layer>): List<PartialStitch> =
        if (layers.all { it.visible }) partials else partials.filter { layers.getOrNull(it.layer)?.visible != false }

    /** The backstitch lines on visible layers. Without layers everything is visible. */
    fun visibleBackstitches(lines: List<Backstitch>, layers: List<Layer>): List<Backstitch> =
        if (layers.all { it.visible }) lines else lines.filter { layers.getOrNull(it.layer)?.visible != false }

    const val MAX_LAYERS = 8
    const val MAX_NAME_LENGTH = 30

    fun defaultName(number: Int): String = "Layer $number"

    /**
     * What to store for [layers]: nothing for a single plain layer (the pattern's cells are then the
     * only layer), otherwise the layers themselves.
     */
    fun storable(layers: List<Layer>): List<Layer> =
        if (layers.size == 1 && layers[0].visible && !layers[0].locked) emptyList() else layers

    /** The stitches you see: the topmost visible layer with a stitch wins in each cell. */
    fun composite(layers: List<Layer>, size: Int): ShortArray {
        val result = ShortArray(size)
        for (layer in layers) {
            if (!layer.visible) continue
            val cells = layer.cells
            for (i in 0 until size) if (cells[i].toInt() != 0) result[i] = cells[i]
        }
        return result
    }

    /** True when a layer other than [skip] has a stitch of palette color [colorIndex]. */
    fun usesColor(layers: List<Layer>, skip: Int, colorIndex: Int): Boolean {
        val value = (colorIndex + 1).toShort()
        return layers.withIndex().any { (i, layer) -> i != skip && layer.cells.any { it == value } }
    }

    /** Renumbers the stitches after palette color [colorIndex] was removed from the palette. */
    fun removeColor(layers: List<Layer>, skip: Int, colorIndex: Int): List<Layer> =
        layers.mapIndexed { i, layer ->
            if (i == skip) {
                layer
            } else {
                val cells = layer.cells.copyOf()
                for (c in cells.indices) if (cells[c] > colorIndex + 1) cells[c] = (cells[c] - 1).toShort()
                layer.copy(cells = cells)
            }
        }

    /** A name that is not blank and not too long. */
    fun cleanName(name: String, fallback: String): String =
        name.trim().take(MAX_NAME_LENGTH).ifBlank { fallback }

    /** Moves the layer at [from] to [to] (both inside the list). */
    fun move(layers: List<Layer>, from: Int, to: Int): List<Layer> {
        if (from !in layers.indices || to !in layers.indices || from == to) return layers
        val list = layers.toMutableList()
        list.add(to, list.removeAt(from))
        return list
    }
}
