package com.example.stitchgrid.data.codec

import com.example.stitchgrid.domain.Backstitch
import com.example.stitchgrid.domain.PaletteColor
import com.example.stitchgrid.domain.PartialStitch
import kotlinx.serialization.SerializationException
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.builtins.MapSerializer
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.json.Json

/** JSON encoding for the small, sparse parts of a pattern. */
object PatternJson {
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    private val paletteSerializer = ListSerializer(PaletteColor.serializer())
    private val partialsSerializer = ListSerializer(PartialStitch.serializer())
    private val backstitchesSerializer = ListSerializer(Backstitch.serializer())

    private val layersSerializer = ListSerializer(LayerRecord.serializer())

    fun encodeLayers(value: List<LayerRecord>): String = json.encodeToString(layersSerializer, value)

    fun decodeLayers(text: String): List<LayerRecord> = json.decodeFromString(layersSerializer, text)

    private val rowNotesSerializer = MapSerializer(Int.serializer(), String.serializer())

    fun encodeRowNotes(value: Map<Int, String>): String = json.encodeToString(rowNotesSerializer, value)

    /** Reads row notes; unreadable text gives no notes rather than failing to open the pattern. */
    fun decodeRowNotes(text: String): Map<Int, String> = try {
        json.decodeFromString(rowNotesSerializer, text)
    } catch (e: SerializationException) {
        emptyMap()
    } catch (e: IllegalArgumentException) {
        emptyMap()
    }

    fun encodePalette(value: List<PaletteColor>): String = json.encodeToString(paletteSerializer, value)

    fun decodePalette(text: String): List<PaletteColor> = json.decodeFromString(paletteSerializer, text)

    fun encodePartials(value: List<PartialStitch>): String = json.encodeToString(partialsSerializer, value)

    fun decodePartials(text: String): List<PartialStitch> = json.decodeFromString(partialsSerializer, text)

    fun encodeBackstitches(value: List<Backstitch>): String =
        json.encodeToString(backstitchesSerializer, value)

    fun decodeBackstitches(text: String): List<Backstitch> =
        json.decodeFromString(backstitchesSerializer, text)
}
