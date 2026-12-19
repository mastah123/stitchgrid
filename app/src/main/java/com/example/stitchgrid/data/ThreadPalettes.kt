package com.example.stitchgrid.data

import android.content.Context
import com.example.stitchgrid.data.codec.ThreadPaletteParser
import com.example.stitchgrid.domain.ThreadColor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Loads the bundled thread palettes. Palettes are data files in assets/threads. */
class ThreadPalettes(private val context: Context) {
    @Volatile
    private var dmcCache: List<ThreadColor>? = null

    suspend fun dmc(): List<ThreadColor> = dmcCache ?: withContext(Dispatchers.IO) {
        val text = context.assets.open("threads/dmc.json").bufferedReader().use { it.readText() }
        ThreadPaletteParser.parse(text).also { dmcCache = it }
    }
}
