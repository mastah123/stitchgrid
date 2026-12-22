package com.example.stitchgrid.data

import com.example.stitchgrid.data.codec.CellCodec
import com.example.stitchgrid.data.codec.LayerCodec
import com.example.stitchgrid.data.codec.PatternJson
import com.example.stitchgrid.data.db.PatternEntity
import com.example.stitchgrid.data.db.PatternSummaryRow
import com.example.stitchgrid.domain.CraftType
import com.example.stitchgrid.domain.Layer
import com.example.stitchgrid.domain.Pattern
import com.example.stitchgrid.domain.PatternShape
import com.example.stitchgrid.domain.PatternSummary
import kotlinx.serialization.SerializationException

fun Pattern.toEntity(): PatternEntity = PatternEntity(
    id = id,
    name = name,
    craftType = craftType.name,
    width = width,
    height = height,
    createdAt = createdAt,
    updatedAt = updatedAt,
    paletteJson = PatternJson.encodePalette(palette),
    cells = CellCodec.encode(cells),
    partialsJson = PatternJson.encodePartials(partials),
    backstitchesJson = PatternJson.encodeBackstitches(backstitches),
    progress = progress,
    stitchCount = stitchCount,
    doneCount = doneCount,
    folder = folder,
    trackedMillis = trackedMillis,
    shape = shape.name,
    favorite = favorite,
    rowNotesJson = PatternJson.encodeRowNotes(rowNotes),
    layersJson = PatternJson.encodeLayers(LayerCodec.encode(layers)),
)

fun PatternEntity.toDomain(): Pattern = Pattern(
    id = id,
    name = name,
    craftType = CraftType.fromName(craftType),
    width = width,
    height = height,
    palette = PatternJson.decodePalette(paletteJson),
    cells = CellCodec.decode(cells, width * height),
    partials = PatternJson.decodePartials(partialsJson),
    backstitches = PatternJson.decodeBackstitches(backstitchesJson),
    progress = progress,
    createdAt = createdAt,
    updatedAt = updatedAt,
    folder = folder,
    trackedMillis = trackedMillis,
    shape = PatternShape.fromName(shape),
    favorite = favorite,
    rowNotes = PatternJson.decodeRowNotes(rowNotesJson),
    layers = decodeLayersOrNone(),
)

/** Layers that cannot be read are dropped; the composite in the cells is still there. */
private fun PatternEntity.decodeLayersOrNone(): List<Layer> = try {
    LayerCodec.decode(PatternJson.decodeLayers(layersJson), width * height, PatternJson.decodePalette(paletteJson).size)
} catch (e: SerializationException) {
    emptyList()
} catch (e: IllegalArgumentException) {
    emptyList()
}

fun PatternSummaryRow.toDomain(): PatternSummary = PatternSummary(
    id = id,
    name = name,
    craftType = CraftType.fromName(craftType),
    width = width,
    height = height,
    createdAt = createdAt,
    updatedAt = updatedAt,
    stitchCount = stitchCount,
    doneCount = doneCount,
    folder = folder,
    trackedMillis = trackedMillis,
    favorite = favorite,
)
