package com.example.stitchgrid.data

import com.example.stitchgrid.data.db.PatternDao
import com.example.stitchgrid.domain.Anchor
import com.example.stitchgrid.domain.CropMargins
import com.example.stitchgrid.domain.Layer
import com.example.stitchgrid.domain.cropped
import com.example.stitchgrid.domain.Backstitch
import com.example.stitchgrid.domain.CraftType
import com.example.stitchgrid.domain.PaletteColor
import com.example.stitchgrid.domain.PartialStitch
import com.example.stitchgrid.domain.Pattern
import com.example.stitchgrid.domain.PatternRules
import com.example.stitchgrid.domain.PatternShape
import com.example.stitchgrid.domain.PatternSummary
import com.example.stitchgrid.data.codec.PatternJson
import com.example.stitchgrid.domain.ProgressBits
import com.example.stitchgrid.domain.tracking.RowNotes
import com.example.stitchgrid.domain.resized
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** The single entry point the UI uses to read and change patterns. */
class PatternRepository(
    private val dao: PatternDao,
    private val onDeleted: (Long) -> Unit = {},
    private val clock: () -> Long = System::currentTimeMillis,
) {
    fun observeSummaries(): Flow<List<PatternSummary>> =
        dao.observeSummaries().map { rows -> rows.map { it.toDomain() } }

    fun observeSummary(id: Long): Flow<PatternSummary?> =
        dao.observeSummary(id).map { it?.toDomain() }

    suspend fun getPattern(id: Long): Pattern? = dao.getById(id)?.toDomain()

    /** Creates an empty pattern and returns its id. Throws if the name or size is invalid. */
    suspend fun create(
        name: String,
        craftType: CraftType,
        width: Int,
        height: Int,
        shape: PatternShape = PatternShape.SQUARE,
    ): Long {
        require(PatternRules.isValidName(name)) { "Pattern name must not be blank" }
        val pattern = Pattern.empty(
            name = PatternRules.normalizeName(name),
            craftType = craftType,
            width = width,
            height = height,
            now = clock(),
            shape = shape,
        )
        return dao.insert(pattern.toEntity())
    }

    /**
     * Creates a pattern from an imported design (see ImageImporter) and returns its id. Throws if
     * the name is blank or the size, palette or cells are invalid.
     */
    suspend fun createFromImport(
        name: String,
        craftType: CraftType,
        width: Int,
        height: Int,
        palette: List<PaletteColor>,
        cells: ShortArray,
        shape: PatternShape = PatternShape.SQUARE,
    ): Long {
        require(PatternRules.isValidName(name)) { "Pattern name must not be blank" }
        val now = clock()
        val pattern = Pattern.empty(PatternRules.normalizeName(name), craftType, width, height, now, shape)
            .withDesign(palette, cells, emptyList(), emptyList(), now)
        return dao.insert(pattern.toEntity())
    }

    /** Every pattern with its full design, oldest first. Used for backups. */
    suspend fun getAllPatterns(): List<Pattern> = dao.getAll().map { it.toDomain() }

    /** Adds [patterns] as new patterns (their ids are ignored). Returns how many were added. */
    suspend fun importPatterns(patterns: List<Pattern>): Int {
        for (pattern in patterns) dao.insert(pattern.toEntity().copy(id = 0))
        return patterns.size
    }

    /** Returns false when the name is blank or the pattern no longer exists. */
    suspend fun rename(id: Long, name: String): Boolean {
        if (!PatternRules.isValidName(name)) return false
        return dao.rename(id, PatternRules.normalizeName(name), clock()) > 0
    }

    /**
     * Copies the design of a pattern under [newName]. Progress starts again from zero.
     * Returns the new id, or null when the source no longer exists.
     */
    suspend fun duplicate(id: Long, newName: String): Long? {
        val source = dao.getById(id) ?: return null
        val now = clock()
        val copy = source.copy(
            id = 0,
            name = PatternRules.normalizeName(newName).ifBlank { source.name },
            createdAt = now,
            updatedAt = now,
            progress = ProgressBits.create(source.width * source.height),
            doneCount = 0,
            trackedMillis = 0,
            favorite = false,
        )
        return dao.insert(copy)
    }

    /**
     * Saves the editable design of a pattern. Progress is kept, except for cells that no longer
     * hold a stitch. Returns false when the pattern no longer exists.
     */
    suspend fun saveDesign(
        id: Long,
        palette: List<PaletteColor>,
        cells: ShortArray,
        partials: List<PartialStitch>,
        backstitches: List<Backstitch>,
        layers: List<Layer> = emptyList(),
    ): Boolean {
        val current = dao.getById(id)?.toDomain() ?: return false
        val updated = current.withDesign(palette, cells, partials, backstitches, clock(), layers)
        dao.update(updated.toEntity())
        return true
    }

    /**
     * Changes the grid size, keeping content relative to the anchors (see [resized]). Throws if
     * the size is outside the allowed range. Returns false when the pattern no longer exists.
     */
    suspend fun resize(id: Long, newWidth: Int, newHeight: Int, anchorX: Anchor, anchorY: Anchor): Boolean {
        require(newWidth in PatternRules.MIN_SIZE..PatternRules.MAX_SIZE) { "Invalid width: $newWidth" }
        require(newHeight in PatternRules.MIN_SIZE..PatternRules.MAX_SIZE) { "Invalid height: $newHeight" }
        val current = dao.getById(id)?.toDomain() ?: return false
        dao.update(current.resized(newWidth, newHeight, anchorX, anchorY, clock()).toEntity())
        return true
    }

    /**
     * Moves the edges of the grid (see [cropped]). Throws if the new size is outside the allowed
     * range. Returns false when the pattern no longer exists.
     */
    suspend fun crop(id: Long, margins: CropMargins): Boolean {
        val current = dao.getById(id)?.toDomain() ?: return false
        require(margins.isValid(current.width, current.height)) { "Invalid crop: $margins" }
        dao.update(current.cropped(margins, clock()).toEntity())
        return true
    }

    /**
     * Saves which cells are done. Progress on cells without a stitch is dropped.
     * Returns false when the pattern no longer exists.
     */
    suspend fun saveProgress(id: Long, progress: ByteArray): Boolean {
        val current = dao.getById(id)?.toDomain() ?: return false
        dao.update(current.withProgress(progress, clock()).toEntity())
        return true
    }

    /** Puts a pattern in [folder] (blank for no folder). Returns false when the pattern no longer exists. */
    suspend fun setFolder(id: Long, folder: String): Boolean =
        dao.setFolder(id, PatternRules.normalizeFolder(folder)) > 0

    /**
     * Sets or clears (blank [text]) the note of one row. Returns false when the row is outside
     * the grid or the pattern no longer exists.
     */
    suspend fun setRowNote(id: Long, row: Int, text: String): Boolean {
        val current = dao.getById(id)?.toDomain() ?: return false
        if (row !in 0 until current.height) return false
        val notes = RowNotes.with(current.rowNotes, row, text)
        return dao.setRowNotes(id, PatternJson.encodeRowNotes(notes)) > 0
    }

    /** Marks or unmarks a favorite. Returns false when the pattern no longer exists. */
    suspend fun setFavorite(id: Long, favorite: Boolean): Boolean = dao.setFavorite(id, favorite) > 0

    /** Adds [millis] of tracked time. Returns false when there is nothing to add or the pattern is gone. */
    suspend fun addTrackedTime(id: Long, millis: Long): Boolean =
        millis > 0 && dao.addTrackedTime(id, millis) > 0

    suspend fun delete(id: Long) {
        dao.delete(id)
        onDeleted(id)
    }
}
