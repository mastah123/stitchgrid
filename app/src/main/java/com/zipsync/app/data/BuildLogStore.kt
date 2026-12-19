package com.zipsync.app.data

import android.content.Context
import com.zipsync.app.build.BuildRecord
import com.zipsync.app.model.BuildLog
import com.zipsync.app.model.BuildLogEntry
import java.io.File

/** One small file per project in the app's private storage, holding its finished builds. */
class BuildLogStore(context: Context) {
    private val folder = File(context.filesDir, "buildlog")

    fun load(projectId: String): List<BuildLogEntry> =
        BuildLog.decode(runCatching { file(projectId).takeIf { it.exists() }?.readText() }.getOrNull())

    @Synchronized
    fun record(record: BuildRecord) {
        val entry = BuildLog.from(record) ?: return
        runCatching {
            folder.mkdirs()
            file(record.projectId).writeText(BuildLog.encode(BuildLog.add(load(record.projectId), entry)))
        }
    }

    fun delete(projectId: String) {
        runCatching { file(projectId).delete() }
    }

    private fun file(projectId: String) = File(folder, projectId.filter { it.isLetterOrDigit() || it == '-' } + ".json")
}
