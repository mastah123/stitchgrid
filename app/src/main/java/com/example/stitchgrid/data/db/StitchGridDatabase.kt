package com.example.stitchgrid.data.db

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [PatternEntity::class], version = 1, exportSchema = true)
abstract class StitchGridDatabase : RoomDatabase() {
    abstract fun patternDao(): PatternDao

    companion object {
        const val NAME = "stitchgrid.db"
    }
}
