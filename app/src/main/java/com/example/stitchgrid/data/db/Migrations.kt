package com.example.stitchgrid.data.db

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

object Migrations {
    /** 0.8.0: patterns can be put in a folder. Existing patterns start without one. */
    val MIGRATION_1_2 = object : Migration(1, 2) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("ALTER TABLE patterns ADD COLUMN folder TEXT NOT NULL DEFAULT ''")
        }
    }
}
