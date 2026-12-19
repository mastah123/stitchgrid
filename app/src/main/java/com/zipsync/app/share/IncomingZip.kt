package com.zipsync.app.share

import android.content.Context
import android.net.Uri
import android.provider.DocumentsContract
import android.provider.OpenableColumns
import java.io.File
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.util.UUID
import com.zipsync.app.model.ZipLink

/** A private copy of a received zip, plus where it came from. */
data class IncomingZip(val file: File, val name: String, val source: Uri)

object IncomingZips {
    private const val MAX_SIZE = 500L * 1024 * 1024

    private fun directory(context: Context) = File(context.cacheDir, "incoming")

    fun clearAll(context: Context) {
        directory(context).listFiles()?.forEach { it.delete() }
    }

    fun copy(context: Context, source: Uri): IncomingZip {
        val name = displayName(context, source)
        val input = context.contentResolver.openInputStream(source) ?: throw IOException("Couldn't open the file.")
        return IncomingZip(write(context, input), name, source)
    }

    /** Downloads a zip from an https link into a private copy. Redirects stay on https. */
    fun download(context: Context, link: String): IncomingZip {
        val connection = URL(link).openConnection() as HttpURLConnection
        connection.connectTimeout = 15_000
        connection.readTimeout = 30_000
        connection.instanceFollowRedirects = true
        try {
            if (connection.responseCode != HttpURLConnection.HTTP_OK) {
                throw IOException("The link answered ${connection.responseCode}. Private links need to be opened in a browser.")
            }
            if (connection.contentLengthLong > MAX_SIZE) throw IOException("The zip is larger than 500 MB.")
            val file = write(context, connection.inputStream)
            return IncomingZip(file, ZipLink.fileName(link), Uri.parse(link))
        } finally {
            connection.disconnect()
        }
    }

    private fun write(context: Context, input: java.io.InputStream): File {
        val target = File(directory(context).apply { mkdirs() }, "${UUID.randomUUID()}.zip")
        try {
            input.use { stream ->
                target.outputStream().use { output ->
                    val buffer = ByteArray(64 * 1024)
                    var total = 0L
                    while (true) {
                        val count = stream.read(buffer)
                        if (count < 0) break
                        total += count
                        if (total > MAX_SIZE) throw IOException("The zip is larger than 500 MB.")
                        output.write(buffer, 0, count)
                    }
                }
            }
        } catch (e: Exception) {
            target.delete()
            throw e
        }
        return target
    }

    /** Returns false when Android does not allow deleting the original. */
    fun deleteOriginal(context: Context, zip: IncomingZip): Boolean = runCatching {
        // A downloaded zip has no original on the phone.
        if (zip.source.scheme == "https") return@runCatching true
        if (DocumentsContract.isDocumentUri(context, zip.source)) {
            DocumentsContract.deleteDocument(context.contentResolver, zip.source)
        } else {
            context.contentResolver.delete(zip.source, null, null) > 0
        }
    }.getOrDefault(false)

    private fun displayName(context: Context, uri: Uri): String = runCatching {
        context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use {
            if (it.moveToFirst()) it.getString(0) else null
        }
    }.getOrNull() ?: "shared.zip"
}
