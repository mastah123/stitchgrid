package com.example.stitchgrid.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface PatternDao {
    @Query(
        "SELECT id, name, craftType, width, height, createdAt, updatedAt, stitchCount, doneCount, folder, trackedMillis, favorite " +
            "FROM patterns ORDER BY updatedAt DESC, id DESC",
    )
    fun observeSummaries(): Flow<List<PatternSummaryRow>>

    @Query(
        "SELECT id, name, craftType, width, height, createdAt, updatedAt, stitchCount, doneCount, folder, trackedMillis, favorite " +
            "FROM patterns WHERE id = :id",
    )
    fun observeSummary(id: Long): Flow<PatternSummaryRow?>

    @Query("SELECT * FROM patterns ORDER BY id")
    suspend fun getAll(): List<PatternEntity>

    @Query("SELECT * FROM patterns WHERE id = :id")
    suspend fun getById(id: Long): PatternEntity?

    @Insert
    suspend fun insert(entity: PatternEntity): Long

    @Update
    suspend fun update(entity: PatternEntity)

    /** Returns the number of rows changed (0 when the id does not exist). */
    @Query("UPDATE patterns SET name = :name, updatedAt = :updatedAt WHERE id = :id")
    suspend fun rename(id: Long, name: String, updatedAt: Long): Int

    /** Moves a pattern to a folder (empty text for no folder). Returns the number of rows changed. */
    @Query("UPDATE patterns SET folder = :folder WHERE id = :id")
    suspend fun setFolder(id: Long, folder: String): Int

    /** Marks or unmarks a pattern as a favorite. Returns the number of rows changed. */
    @Query("UPDATE patterns SET favorite = :favorite WHERE id = :id")
    suspend fun setFavorite(id: Long, favorite: Boolean): Int

    /** Replaces the row notes of a pattern. Returns the number of rows changed. */
    @Query("UPDATE patterns SET rowNotesJson = :json WHERE id = :id")
    suspend fun setRowNotes(id: Long, json: String): Int

    /** Adds tracked time to a pattern without touching anything else. Returns the number of rows changed. */
    @Query("UPDATE patterns SET trackedMillis = trackedMillis + :millis WHERE id = :id")
    suspend fun addTrackedTime(id: Long, millis: Long): Int

    @Query("DELETE FROM patterns WHERE id = :id")
    suspend fun delete(id: Long)
}
