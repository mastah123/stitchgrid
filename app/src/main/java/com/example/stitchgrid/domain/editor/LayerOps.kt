package com.example.stitchgrid.domain.editor

import com.example.stitchgrid.domain.Layer
import com.example.stitchgrid.domain.Layers

/** A layer stack and which layer is being edited. */
class LayerStack(val layers: List<Layer>, val active: Int)

/** Structural changes to a layer stack. Each returns null when the change is not allowed. */
object LayerOps {
    /** Adds an empty layer on top and makes it the active one. */
    fun add(stack: LayerStack, cellCount: Int): LayerStack? {
        if (stack.layers.size >= Layers.MAX_LAYERS) return null
        val layer = Layer(Layers.defaultName(nextNumber(stack.layers)), cells = ShortArray(cellCount))
        return LayerStack(stack.layers + layer, stack.layers.size)
    }

    /** Removes a layer with everything on it. The last layer can not be removed. */
    fun delete(stack: LayerStack, index: Int): LayerStack? {
        if (stack.layers.size <= 1 || index !in stack.layers.indices) return null
        val layers = stack.layers.filterIndexed { i, _ -> i != index }
        val active = when {
            index < stack.active -> stack.active - 1
            index == stack.active -> stack.active.coerceAtMost(layers.size - 1)
            else -> stack.active
        }
        return LayerStack(layers, active)
    }

    /** Moves a layer up (+1) or down (-1) in the stack; the active layer stays the same layer. */
    fun move(stack: LayerStack, index: Int, delta: Int): LayerStack? {
        val target = index + delta
        if (index !in stack.layers.indices || target !in stack.layers.indices) return null
        val active = when (stack.active) {
            index -> target
            target -> index
            else -> stack.active
        }
        return LayerStack(Layers.move(stack.layers, index, target), active)
    }

    /** Where the stitches of each layer go after layer [index] is deleted: null for the deleted one. */
    fun layerAfterDelete(index: Int): (Int) -> Int? = { layer ->
        when {
            layer == index -> null
            layer > index -> layer - 1
            else -> layer
        }
    }

    /** Where the stitches of each layer go after layer [from] is moved to position [to]. */
    fun layerAfterMove(from: Int, to: Int): (Int) -> Int? = { layer ->
        when {
            layer == from -> to
            from < to && layer in (from + 1)..to -> layer - 1
            from > to && layer in to until from -> layer + 1
            else -> layer
        }
    }

    private fun nextNumber(layers: List<Layer>): Int {
        var n = layers.size + 1
        while (layers.any { it.name == Layers.defaultName(n) }) n++
        return n
    }
}
