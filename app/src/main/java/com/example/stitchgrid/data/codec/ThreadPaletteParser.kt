package com.example.stitchgrid.data.codec

import com.example.stitchgrid.domain.ColorMath
import com.example.stitchgrid.domain.ThreadColor
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
private data class ThreadPaletteFile(val brand: String, val colors: List<ThreadEntry>)

@Serializable
private data class ThreadEntry(val code: String, val name: String, val hex: String)

/**
 * Reads a thread palette file: `{"brand": "DMC", "colors": [{"code": "310", "name": "Black",
 * "hex": "000000"}]}`. Entries with an invalid hex value are skipped.
 */
object ThreadPaletteParser {
    private val json = Json { ignoreUnknownKeys = true }

    fun parse(text: String): List<ThreadColor> {
        val file = json.decodeFromString(ThreadPaletteFile.serializer(), text)
        return file.colors.mapNotNull { entry ->
            ColorMath.parseHex(entry.hex)?.let { argb -> ThreadColor(file.brand, entry.code, entry.name, argb) }
        }
    }
}
