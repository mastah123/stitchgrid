package com.example.stitchgrid.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.example.stitchgrid.domain.reference.ReferenceSettings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException

/**
 * Keeps one reference picture per pattern, shrunk, inside the app's private storage, plus how it
 * is shown. Nothing leaves the device and the picture is not part of backups.
 */
class ReferenceImageStore(private val context: Context, private val loader: ImageFileLoader) {
    private val prefs = context.applicationContext.getSharedPreferences(FILE, Context.MODE_PRIVATE)

    private fun file(patternId: Long) = File(File(context.filesDir, DIR), "$patternId.png")

    /** Reads the picture at [uri], shrinks it and stores it for [patternId]. Throws [IOException] on failure. */
    suspend fun save(patternId: Long, uri: Uri) {
        val image = loader.load(uri)
        withContext(Dispatchers.IO) {
            val target = file(patternId)
            target.parentFile?.mkdirs()
            val temp = File(target.parentFile, "${target.name}.tmp")
            val bitmap = Bitmap.createBitmap(image.pixels, image.width, image.height, Bitmap.Config.ARGB_8888)
            try {
                temp.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
            } finally {
                bitmap.recycle()
            }
            if (!temp.renameTo(target)) {
                temp.delete()
                throw IOException("Cannot store the picture")
            }
        }
    }

    /** The stored picture, or null when there is none or it can not be read. */
    suspend fun load(patternId: Long): ImageBitmap? = withContext(Dispatchers.IO) {
        val f = file(patternId)
        if (!f.exists()) null else BitmapFactory.decodeFile(f.path)?.asImageBitmap()
    }

    fun settings(patternId: Long): ReferenceSettings {
        val defaults = ReferenceSettings()
        return ReferenceSettings(
            visible = prefs.getBoolean(key(patternId, VISIBLE), defaults.visible),
            opacityPercent = prefs.getInt(key(patternId, OPACITY), defaults.opacityPercent),
            stretch = prefs.getBoolean(key(patternId, STRETCH), defaults.stretch),
        ).withOpacity(prefs.getInt(key(patternId, OPACITY), defaults.opacityPercent))
    }

    fun saveSettings(patternId: Long, settings: ReferenceSettings) {
        prefs.edit()
            .putBoolean(key(patternId, VISIBLE), settings.visible)
            .putInt(key(patternId, OPACITY), settings.opacityPercent)
            .putBoolean(key(patternId, STRETCH), settings.stretch)
            .apply()
    }

    /** Removes the picture and its settings. */
    fun delete(patternId: Long) {
        file(patternId).delete()
        prefs.edit()
            .remove(key(patternId, VISIBLE))
            .remove(key(patternId, OPACITY))
            .remove(key(patternId, STRETCH))
            .apply()
    }

    private fun key(patternId: Long, name: String) = "ref_${patternId}_$name"

    private companion object {
        const val FILE = "reference"
        const val DIR = "reference"
        const val VISIBLE = "visible"
        const val OPACITY = "opacity"
        const val STRETCH = "stretch"
    }
}
