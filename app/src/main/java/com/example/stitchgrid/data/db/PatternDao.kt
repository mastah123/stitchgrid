package com.example.stitchgrid.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface PatternDao {
    @Query(
        "SELECT id, name, craftType, width, height, createdAt, updatedAt, stitchCount, doneCount " +
            "FROM patterns ORDER BY updatedAt DESC, id DESC",
    )
    fun observeSummaries(): Flow<List<PatternSummaryRow>>

    @Query(
        "SELECT id, name, craftType, width, height, createdAt, updatedAt, stitchCount, doneCount " +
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

    @Query("DELETE FROM patterns WHERE id = :id")
    suspend fun delete(id: Long)
}
