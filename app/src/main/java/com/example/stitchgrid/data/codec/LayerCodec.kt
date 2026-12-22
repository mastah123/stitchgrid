package com.example.stitchgrid.data.codec

import com.example.stitchgrid.domain.Layer
import java.util.Base64
import kotlinx.serialization.Serializable

/** A layer as text: the cells use [CellCodec] and Base64. Shared by the database and backups. */
@Serializable
class LayerRecord(
    val name: String,
    val visible: Boolean = true,
    val locked: Boolean = false,
    val cells: String,
)

object LayerCodec {
    fun encode(layers: List<Layer>): List<LayerRecord> {
        val encoder = Base64.getEncoder()
        return layers.map { LayerRecord(it.name, it.visible, it.locked, encoder.encodeToString(CellCodec.encode(it.cells))) }
    }

    /** Throws [IllegalArgumentException] when a layer does not match [cellCount] or the palette size. */
    fun decode(records: List<LayerRecord>, cellCount: Int, paletteSize: Int): List<Layer> {
        val decoder = Base64.getDecoder()
        return records.map {
            val cells = CellCodec.decode(decoder.decode(it.cells), cellCount)
            require(cells.all { c -> c >= 0 && c <= paletteSize }) { "Layer refers to a missing color" }
            Layer(it.name, it.visible, it.locked, cells)
        }
    }
}
