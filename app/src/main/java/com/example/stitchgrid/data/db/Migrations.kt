package com.example.stitchgrid.data.db

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

object Migrations {
    /** 1.25.0: patterns can have layers. Existing patterns have none (one implicit layer). */
    val MIGRATION_6_7 = object : Migration(6, 7) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("ALTER TABLE patterns ADD COLUMN layersJson TEXT NOT NULL DEFAULT '[]'")
        }
    }

    /** 1.16.0: patterns can have a note per row. Existing patterns start with none. */
    val MIGRATION_5_6 = object : Migration(5, 6) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("ALTER TABLE patterns ADD COLUMN rowNotesJson TEXT NOT NULL DEFAULT '{}'")
        }
    }

    /** 1.3.0: patterns have a board shape. Existing patterns are square. */
    /** 1.10.0: patterns can be favorites. Existing patterns start as normal ones. */
    val MIGRATION_4_5 = object : Migration(4, 5) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("ALTER TABLE patterns ADD COLUMN favorite INTEGER NOT NULL DEFAULT 0")
        }
    }

    val MIGRATION_3_4 = object : Migration(3, 4) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("ALTER TABLE patterns ADD COLUMN shape TEXT NOT NULL DEFAULT 'SQUARE'")
        }
    }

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
