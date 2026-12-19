package com.example.stitchgrid.ui.library

import android.graphics.Bitmap
import android.util.LruCache
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.example.stitchgrid.data.PatternRepository
import com.example.stitchgrid.domain.PatternSummary
import com.example.stitchgrid.domain.library.ThumbnailPixels
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Draws library thumbnails on a background thread and remembers recent ones. */
class ThumbnailLoader(private val repository: PatternRepository) {
    private val cache = LruCache<String, ImageBitmap>(CACHE_SIZE)

    /** The picture for [summary], or null when it cannot be made. Changed patterns get a new picture. */
    suspend fun load(summary: PatternSummary): ImageBitmap? {
        val key = "${summary.id}:${summary.updatedAt}"
        cache.get(key)?.let { return it }
        return try {
            val image = withContext(Dispatchers.Default) {
                val pattern = repository.getPattern(summary.id) ?: return@withContext null
                val pixels = ThumbnailPixels.render(pattern)
                Bitmap.createBitmap(pixels.argb, pixels.width, pixels.height, Bitmap.Config.ARGB_8888).asImageBitmap()
            }
            if (image != null) cache.put(key, image)
            image
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            null
        }
    }

    private companion object {
        const val CACHE_SIZE = 80
    }
}
