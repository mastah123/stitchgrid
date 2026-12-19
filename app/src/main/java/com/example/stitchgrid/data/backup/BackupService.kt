package com.example.stitchgrid.data.backup

import android.content.Context
import android.net.Uri
import com.example.stitchgrid.data.PatternRepository
import com.example.stitchgrid.domain.Pattern
import com.example.stitchgrid.domain.backup.BackupStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException

sealed interface RestoreOutcome {
    data class Restored(val count: Int) : RestoreOutcome
    data class Failed(val error: BackupError) : RestoreOutcome
}

/**
 * Writes and reads `.stitchgrid` files at locations the person chose through the system file
 * dialogs. Restoring only adds patterns; it never changes or removes existing ones.
 */
class BackupService(
    private val context: Context,
    private val repository: PatternRepository,
    private val store: BackupStore,
    private val clock: () -> Long = System::currentTimeMillis,
) {
    /** Saves every pattern to [uri] and remembers the time. Returns how many were saved. */
    suspend fun backupAll(uri: Uri): Int {
        val patterns = repository.getAllPatterns()
        write(patterns, uri)
        store.setLastBackupAt(clock())
        return patterns.size
    }

    /** Saves just [patterns] (for example one pattern) to [uri]. Does not count as a full backup. */
    suspend fun write(patterns: List<Pattern>, uri: Uri) = withContext(Dispatchers.IO) {
        val text = BackupFormat.encode(patterns, clock())
        val stream = context.contentResolver.openOutputStream(uri, "wt") ?: throw IOException("Cannot open file")
        stream.use { it.write(text.toByteArray(Charsets.UTF_8)) }
    }

    suspend fun restore(uri: Uri): RestoreOutcome {
        val text = withContext(Dispatchers.IO) {
            val stream = context.contentResolver.openInputStream(uri) ?: throw IOException("Cannot open file")
            stream.use { it.readBytes().toString(Charsets.UTF_8) }
        }
        return when (val result = BackupFormat.decode(text)) {
            is BackupResult.Failure -> RestoreOutcome.Failed(result.error)
            is BackupResult.Success -> RestoreOutcome.Restored(repository.importPatterns(result.patterns))
        }
    }
}
