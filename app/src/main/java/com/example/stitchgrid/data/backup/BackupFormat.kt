package com.example.stitchgrid.data.backup

import com.example.stitchgrid.data.codec.CellCodec
import com.example.stitchgrid.data.codec.LayerCodec
import com.example.stitchgrid.data.codec.LayerRecord
import com.example.stitchgrid.domain.BraceletKinds
import com.example.stitchgrid.domain.Backstitch
import com.example.stitchgrid.domain.CraftType
import com.example.stitchgrid.domain.PaletteColor
import com.example.stitchgrid.domain.PartialStitch
import com.example.stitchgrid.domain.Layers
import com.example.stitchgrid.domain.Pattern
import com.example.stitchgrid.domain.PatternRules
import com.example.stitchgrid.domain.PatternShape
import com.example.stitchgrid.domain.SymbolPool
import com.example.stitchgrid.domain.tracking.RowNotes
import kotlinx.serialization.SerializationException
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import java.util.Base64

enum class BackupError { NOT_A_BACKUP, NEWER_VERSION, CORRUPT }

sealed interface BackupResult {
    data class Success(val patterns: List<Pattern>) : BackupResult
    data class Failure(val error: BackupError) : BackupResult
}

/**
 * The `.stitchgrid` backup file: one JSON document that holds any number of patterns.
 * It has a format name and a version number so future versions can still read old files.
 */
object BackupFormat {
    const val FORMAT_ID = "stitchgrid"
    const val VERSION = 1
    const val EXTENSION = "stitchgrid"

    @Serializable
    private class BackupFile(
        val format: String,
        val version: Int,
        val exportedAt: Long,
        val patterns: List<BackupPattern>,
    )

    @Serializable
    private class BackupPattern(
        val name: String,
        val craftType: String,
        val width: Int,
        val height: Int,
        val palette: List<PaletteColor>,
        val cells: String,
        val partials: List<PartialStitch> = emptyList(),
        val backstitches: List<Backstitch> = emptyList(),
        val progress: String,
        val createdAt: Long,
        val updatedAt: Long,
        val folder: String = "",
        val trackedMillis: Long = 0,
        val shape: String = "SQUARE",
        val favorite: Boolean = false,
        val rowNotes: Map<Int, String> = emptyMap(),
        val layers: List<LayerRecord> = emptyList(),
    )

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    fun encode(patterns: List<Pattern>, exportedAt: Long): String {
        val encoder = Base64.getEncoder()
        val file = BackupFile(
            format = FORMAT_ID,
            version = VERSION,
            exportedAt = exportedAt,
            patterns = patterns.map { p ->
                BackupPattern(
                    name = p.name,
                    craftType = p.craftType.name,
                    width = p.width,
                    height = p.height,
                    palette = p.palette,
                    cells = encoder.encodeToString(CellCodec.encode(p.cells)),
                    partials = p.partials,
                    backstitches = p.backstitches,
                    progress = encoder.encodeToString(p.progress),
                    createdAt = p.createdAt,
                    updatedAt = p.updatedAt,
                    folder = p.folder,
                    trackedMillis = p.trackedMillis,
                    shape = p.shape.name,
                    favorite = p.favorite,
                    rowNotes = p.rowNotes,
                    layers = LayerCodec.encode(p.layers),
                )
            },
        )
        return json.encodeToString(BackupFile.serializer(), file)
    }

    /** Reads a backup. Returned patterns have id 0 and are ready to be added as new patterns. */
    fun decode(text: String): BackupResult {
        val root: JsonObject = try {
            json.parseToJsonElement(text).jsonObject
        } catch (e: SerializationException) {
            return BackupResult.Failure(BackupError.NOT_A_BACKUP)
        } catch (e: IllegalArgumentException) {
            return BackupResult.Failure(BackupError.NOT_A_BACKUP)
        }
        if ((root["format"] as? JsonPrimitive)?.content != FORMAT_ID) return BackupResult.Failure(BackupError.NOT_A_BACKUP)
        val version: Int? = try {
            root["version"]?.jsonPrimitive?.int
        } catch (e: IllegalArgumentException) {
            null
        }
        if (version == null) return BackupResult.Failure(BackupError.CORRUPT)
        if (version > VERSION) return BackupResult.Failure(BackupError.NEWER_VERSION)
        if (version < 1) return BackupResult.Failure(BackupError.CORRUPT)

        return try {
            val file = json.decodeFromJsonElement(BackupFile.serializer(), root)
            BackupResult.Success(file.patterns.map { toPattern(it) })
        } catch (e: SerializationException) {
            BackupResult.Failure(BackupError.CORRUPT)
        } catch (e: IllegalArgumentException) {
            BackupResult.Failure(BackupError.CORRUPT)
        }
    }

    /** Throws [IllegalArgumentException] when the data is not a valid pattern. */
    private fun toPattern(p: BackupPattern): Pattern {
        require(p.width in PatternRules.MIN_SIZE..PatternRules.MAX_SIZE) { "Bad width" }
        require(p.height in PatternRules.MIN_SIZE..PatternRules.MAX_SIZE) { "Bad height" }
        require(p.palette.size <= SymbolPool.MAX_COLORS) { "Too many colors" }
        val decoder = Base64.getDecoder()
        val shape = PatternShape.fromName(p.shape)
        val cells = CellCodec.decode(decoder.decode(p.cells), p.width * p.height)
        require(cells.all { it >= 0 && it <= p.palette.size }) { "Cell refers to a missing color" }
        require(p.partials.all {
            it.x in 0 until p.width && it.y in 0 until p.height &&
                (it.colorIndex in p.palette.indices || it.colorIndex == BraceletKinds.NO_COLOR)
        }) { "Bad half/quarter stitch" }
        require(p.backstitches.all {
            it.x1 in 0..p.width && it.x2 in 0..p.width && it.y1 in 0..p.height && it.y2 in 0..p.height &&
                it.colorIndex in p.palette.indices
        }) { "Bad backstitch" }

        val layers = LayerCodec.decode(p.layers, p.width * p.height, p.palette.size).take(Layers.MAX_LAYERS)
        for (layer in layers) {
            for (i in layer.cells.indices) {
                if (!shape.contains(p.width, p.height, i % p.width, i / p.width)) layer.cells[i] = 0
            }
        }

        // Stitches outside the board shape are dropped.
        for (i in cells.indices) if (!shape.contains(p.width, p.height, i % p.width, i / p.width)) cells[i] = 0

        val name = PatternRules.normalizeName(p.name).ifBlank { "Untitled" }
        val base = Pattern(
            id = 0,
            name = name,
            craftType = CraftType.fromName(p.craftType),
            width = p.width,
            height = p.height,
            palette = p.palette,
            cells = cells,
            partials = p.partials,
            backstitches = p.backstitches,
            progress = ByteArray((p.width * p.height + 7) / 8),
            createdAt = p.createdAt,
            updatedAt = p.updatedAt,
            folder = PatternRules.normalizeFolder(p.folder),
            trackedMillis = p.trackedMillis.coerceAtLeast(0),
            shape = shape,
            favorite = p.favorite,
            rowNotes = RowNotes.sanitized(p.rowNotes, p.height),
            layers = layers,
        )
        return base.withProgress(decoder.decode(p.progress), p.updatedAt)
    }
}
