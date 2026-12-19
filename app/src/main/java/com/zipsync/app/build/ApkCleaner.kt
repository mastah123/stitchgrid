package com.zipsync.app.build

import java.io.File
import java.util.Locale

/** Deletes downloaded APK files. Build results and commit history are never touched. */
object ApkCleaner {
    data class Result(val files: Int, val bytes: Long)

    /** Deletes these files, and their folder if nothing else is left in it. */
    fun deleteFiles(paths: List<String>): Result {
        var files = 0
        var bytes = 0L
        paths.map(::File).filter { it.isFile }.forEach { file ->
            val size = file.length()
            val parent = file.parentFile
            if (file.delete()) {
                files++
                bytes += size
                if (parent != null && parent.list().orEmpty().isEmpty()) parent.delete()
            }
        }
        return Result(files, bytes)
    }

    /** Deletes everything downloaded for one project: its current APK and the saved earlier builds. */
    fun clearProject(filesDir: File, projectId: String): Result {
        val home = File(filesDir, "artifacts/$projectId")
        val apks = home.walkTopDown().filter { it.isFile && it.name.endsWith(".apk", ignoreCase = true) }.toList()
        val result = Result(apks.size, apks.sumOf { it.length() })
        home.listFiles().orEmpty().forEach { it.deleteRecursively() }
        return result
    }

    fun describe(result: Result): String = when {
        result.files == 0 -> "The APK was already gone."
        else -> "Deleted ${result.files} ${if (result.files == 1) "APK" else "APKs"} " +
            "(${String.format(Locale.US, "%.1f", result.bytes / 1_048_576.0)} MB)."
    }
}
