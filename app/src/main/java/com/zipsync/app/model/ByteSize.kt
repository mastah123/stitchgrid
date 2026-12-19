package com.zipsync.app.model

import java.util.Locale

/** Turns a byte count into text such as "850 KB" or "12.4 MB". */
object ByteSize {
    private const val KB = 1024.0
    private const val MB = 1024.0 * 1024.0
    private const val GB = MB * 1024.0

    fun format(bytes: Long): String = when {
        bytes <= 0 -> "0 KB"
        bytes < MB -> String.format(Locale.US, "%d KB", Math.max(1L, Math.round(bytes / KB)))
        bytes < GB -> String.format(Locale.US, "%.1f MB", bytes / MB)
        else -> String.format(Locale.US, "%.2f GB", bytes / GB)
    }
}
