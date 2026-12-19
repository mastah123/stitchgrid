package com.zipsync.app.data

import android.content.Context
import com.zipsync.app.git.CommitEntry
import com.zipsync.app.git.HistoryCodec
import java.io.File

/** One small file per project in the app's private storage, holding its last commit list. */
class HistoryStore(context: Context) {
    private val folder = File(context.filesDir, "history")

    fun load(projectId: String): List<CommitEntry>? =
        runCatching { HistoryCodec.decode(file(projectId).takeIf { it.exists() }?.readText()) }.getOrNull()

    fun save(projectId: String, entries: List<CommitEntry>) {
        runCatching {
            folder.mkdirs()
            file(projectId).writeText(HistoryCodec.encode(entries))
        }
    }

    fun delete(projectId: String) {
        runCatching { file(projectId).delete() }
    }

    private fun file(projectId: String) = File(folder, projectId.filter { it.isLetterOrDigit() || it == '-' } + ".json")
}
