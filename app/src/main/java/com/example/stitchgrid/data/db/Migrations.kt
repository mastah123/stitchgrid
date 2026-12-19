package com.example.stitchgrid.data.db

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

object Migrations {
    /** 0.9.0: time spent in the tracker is kept per pattern. Existing patterns start at zero. */
    val MIGRATION_2_3 = object : Migration(2, 3) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("ALTER TABLE patterns ADD COLUMN trackedMillis INTEGER NOT NULL DEFAULT 0")
        }
    }

    /** 0.8.0: patterns can be put in a folder. Existing patterns start without one. */
    val MIGRATION_1_2 = object : Migration(1, 2) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("ALTER TABLE patterns ADD COLUMN folder TEXT NOT NULL DEFAULT ''")
        }
    }
}
