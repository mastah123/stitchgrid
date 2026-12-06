package com.example.stitchgrid.data.codec

import com.example.stitchgrid.domain.Backstitch
import com.example.stitchgrid.domain.PaletteColor
import com.example.stitchgrid.domain.PartialStitch
import kotlinx.serialization.builtins.ListSerializer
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

    fun encodePalette(value: List<PaletteColor>): String = json.encodeToString(paletteSerializer, value)

    fun decodePalette(text: String): List<PaletteColor> = json.decodeFromString(paletteSerializer, text)

    fun encodePartials(value: List<PartialStitch>): String = json.encodeToString(partialsSerializer, value)

    fun decodePartials(text: String): List<PartialStitch> = json.decodeFromString(partialsSerializer, text)

    fun encodeBackstitches(value: List<Backstitch>): String =
        json.encodeToString(backstitchesSerializer, value)

    fun decodeBackstitches(text: String): List<Backstitch> =
        json.decodeFromString(backstitchesSerializer, text)
}
