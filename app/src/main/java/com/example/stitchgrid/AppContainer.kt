package com.example.stitchgrid

import android.content.Context
import androidx.room.Room
import com.example.stitchgrid.data.PatternRepository
import com.example.stitchgrid.data.ThreadPalettes
import com.example.stitchgrid.data.db.StitchGridDatabase

/** Creates and holds the app-wide objects. Kept simple on purpose, no DI framework. */
class AppContainer(context: Context) {
    private val database: StitchGridDatabase = Room.databaseBuilder(
        context.applicationContext,
        StitchGridDatabase::class.java,
        StitchGridDatabase.NAME,
    ).build()

    val patternRepository: PatternRepository = PatternRepository(database.patternDao())

    val threadPalettes: ThreadPalettes = ThreadPalettes(context.applicationContext)
}
