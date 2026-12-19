package com.zipsync.app.safety

import com.zipsync.app.git.ChangePlan
import com.zipsync.app.model.ByteSize

/** Warns about very large files and binary files that a project does not usually keep in Git. */
object FileChecks {
    const val LARGE_BYTES = 25L * 1024 * 1024
    private val BINARY = setOf(
        "apk", "aab", "jar", "aar", "zip", "so", "dll", "exe", "jks", "keystore", "p12", "pfx", "db", "sqlite",
    )

    fun warnings(plan: ChangePlan): List<String> {
        val result = mutableListOf<String>()
        val large = plan.writes.filter { it.size >= LARGE_BYTES }
        if (large.isNotEmpty()) {
            result += "Large files (over ${ByteSize.format(LARGE_BYTES)}): " +
                large.joinToString { "${it.path} (${ByteSize.format(it.size)})" }
        }
        val binary = plan.writes
            .filter { it.path !in plan.trackedPaths && extension(it.path) in BINARY }
            .map { it.path }
        if (binary.isNotEmpty()) result += "New binary files: ${binary.joinToString()}"
        return result
    }

    private fun extension(path: String) = path.substringAfterLast('/').substringAfterLast('.', "").lowercase()
}
