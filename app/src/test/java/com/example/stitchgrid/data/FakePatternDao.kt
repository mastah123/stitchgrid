package com.example.stitchgrid.data

import com.example.stitchgrid.data.db.PatternDao
import com.example.stitchgrid.data.db.PatternEntity
import com.example.stitchgrid.data.db.PatternSummaryRow
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

/** In-memory stand-in for the Room DAO, so repository logic can be tested on the JVM. */
class FakePatternDao : PatternDao {
    private val rows = MutableStateFlow<List<PatternEntity>>(emptyList())
    private var nextId = 1L

    override fun observeSummaries(): Flow<List<PatternSummaryRow>> = rows.map { list ->
        list
            .sortedWith(compareByDescending<PatternEntity> { it.updatedAt }.thenByDescending { it.id })
            .map { it.toRow() }
    }

    override fun observeSummary(id: Long): Flow<PatternSummaryRow?> =
        rows.map { list -> list.firstOrNull { it.id == id }?.toRow() }

    override suspend fun getAll(): List<PatternEntity> = rows.value.sortedBy { it.id }

    override suspend fun getById(id: Long): PatternEntity? = rows.value.firstOrNull { it.id == id }

    override suspend fun insert(entity: PatternEntity): Long {
        val id = nextId++
        rows.value = rows.value + entity.copy(id = id)
        return id
    }

    override suspend fun rename(id: Long, name: String, updatedAt: Long): Int {
        var changed = 0
        rows.value = rows.value.map {
            if (it.id == id) {
                changed++
                it.copy(name = name, updatedAt = updatedAt)
            } else {
                it
            }
        }
        return changed
    }

    override suspend fun update(entity: PatternEntity) {
        rows.value = rows.value.map { if (it.id == entity.id) entity else it }
    }

    override suspend fun delete(id: Long) {
        rows.value = rows.value.filterNot { it.id == id }
    }

    override suspend fun setFolder(id: Long, folder: String): Int {
        var changed = 0
        rows.value = rows.value.map {
            if (it.id == id) {
                changed++
                it.copy(folder = folder)
            } else {
                it
            }
        }
        return changed
    }

    override suspend fun setFavorite(id: Long, favorite: Boolean): Int {
        var changed = 0
        rows.value = rows.value.map {
            if (it.id == id) {
                changed++
                it.copy(favorite = favorite)
            } else {
                it
            }
        }
        return changed
    }

    override suspend fun setRowNotes(id: Long, json: String): Int {
        var changed = 0
        rows.value = rows.value.map {
            if (it.id == id) {
                changed++
                it.copy(rowNotesJson = json)
            } else {
                it
            }
        }
        return changed
    }

    override suspend fun addTrackedTime(id: Long, millis: Long): Int {
        var changed = 0
        rows.value = rows.value.map {
            if (it.id == id) {
                changed++
                it.copy(trackedMillis = it.trackedMillis + millis)
            } else {
                it
            }
        }
        return changed
    }

    private fun PatternEntity.toRow() = PatternSummaryRow(
        id = id,
        name = name,
        craftType = craftType,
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
}
