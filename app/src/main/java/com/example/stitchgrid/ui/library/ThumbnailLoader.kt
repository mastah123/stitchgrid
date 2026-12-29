package com.example.stitchgrid.ui.library

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.LruCache
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.example.stitchgrid.data.PatternRepository
import com.example.stitchgrid.domain.PatternSummary
import com.example.stitchgrid.domain.library.ThumbnailPixels
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

/** Draws library thumbnails on a background thread and remembers recent ones. */
class ThumbnailLoader(private val repository: PatternRepository, private val folder: File? = null) {
    private val cache = LruCache<String, ImageBitmap>(CACHE_SIZE)

    /** The picture for [summary], or null when it cannot be made. Changed patterns get a new picture. */
    suspend fun load(summary: PatternSummary): ImageBitmap? {
        val key = "${summary.id}:${summary.updatedAt}"
        cache.get(key)?.let { return it }
        return try {
            val image = withContext(Dispatchers.Default) {
                val file = folder?.let { File(it, fileName(summary)) }
                readFile(file)?.let { return@withContext it }
                val pattern = repository.getPattern(summary.id) ?: return@withContext null
                val pixels = ThumbnailPixels.render(pattern)
                val bitmap = Bitmap.createBitmap(pixels.argb, pixels.width, pixels.height, Bitmap.Config.ARGB_8888)
                writeFile(file, bitmap, summary)
                bitmap.asImageBitmap()
            }
            if (image != null) cache.put(key, image)
            image
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            null
        }
    }

    private fun fileName(summary: PatternSummary) = "${summary.id.toString().filter { it.isLetterOrDigit() }}_${summary.updatedAt}_v$RENDER_VERSION.png"

    /** A saved picture, or null when there is none or it cannot be read. */
    private fun readFile(file: File?): ImageBitmap? {
        if (file == null || !file.isFile) return null
        return try {
            BitmapFactory.decodeFile(file.path)?.asImageBitmap()
        } catch (e: Exception) {
            null
        }
    }

    /** Saves the picture on the device (cache folder) and removes older pictures of the same pattern. */
    private fun writeFile(file: File?, bitmap: Bitmap, summary: PatternSummary) {
        if (file == null) return
        try {
            file.parentFile?.mkdirs()
            val prefix = summary.id.toString().filter { it.isLetterOrDigit() } + "_"
            file.parentFile?.listFiles()?.forEach { if (it.name.startsWith(prefix) && it != file) it.delete() }
            val temp = File(file.path + ".tmp")
            temp.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
            if (!temp.renameTo(file)) temp.delete()
        } catch (e: Exception) {
            // The picture is only a speed-up; it is drawn again next time.
        }
    }

    private companion object {
        const val CACHE_SIZE = 80

        /** Raise when the thumbnail drawing changes, so saved pictures are made again. */
        const val RENDER_VERSION = 1
    }
}
