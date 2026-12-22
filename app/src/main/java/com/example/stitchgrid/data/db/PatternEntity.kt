package com.example.stitchgrid.data.db

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Database row for a pattern. Large and sparse parts are stored in compact columns:
 * [cells] as little endian shorts, [progress] as a bitset, the rest as JSON text.
 * [stitchCount] and [doneCount] are cached so lists can show progress without loading blobs.
 */
@Entity(tableName = "patterns")
data class PatternEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val craftType: String,
    val width: Int,
    val height: Int,
    val createdAt: Long,
    val updatedAt: Long,
    val paletteJson: String,
    @ColumnInfo(typeAffinity = ColumnInfo.BLOB) val cells: ByteArray,
    val partialsJson: String,
    val backstitchesJson: String,
    @ColumnInfo(typeAffinity = ColumnInfo.BLOB) val progress: ByteArray,
    val stitchCount: Int,
    val doneCount: Int,
    @ColumnInfo(defaultValue = "''") val folder: String = "",
    @ColumnInfo(defaultValue = "0") val trackedMillis: Long = 0,
    @ColumnInfo(defaultValue = "'SQUARE'") val shape: String = "SQUARE",
    @ColumnInfo(defaultValue = "0") val favorite: Boolean = false,
    @ColumnInfo(defaultValue = "'{}'") val rowNotesJson: String = "{}",
    @ColumnInfo(defaultValue = "'[]'") val layersJson: String = "[]",
)
