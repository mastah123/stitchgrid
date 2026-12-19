package com.zipsync.app.build

import java.io.File

data class ApkEntry(val path: String, val sha: String, val builtAt: Long)

/** Downloaded builds are kept in folders named "<commit>-<time>". */
object ApkHistory {
    const val KEEP = 3

    private data class BuildDir(val dir: File, val sha: String, val builtAt: Long)

    /** Newest first. */
    fun list(filesDir: File, projectId: String): List<ApkEntry> =
        buildDirs(File(filesDir, "artifacts/$projectId")).flatMap { build ->
            build.dir.walkTopDown()
                .filter { it.isFile && it.name.endsWith(".apk", ignoreCase = true) }
                .map { ApkEntry(it.path, build.sha, build.builtAt) }
                .toList()
        }

    /** Deletes all but the newest builds, and anything that is not a build folder. */
    fun prune(home: File, keep: Int = KEEP) {
        val builds = buildDirs(home)
        builds.drop(keep).forEach { it.dir.deleteRecursively() }
        val known = builds.map { it.dir }.toSet()
        home.listFiles()?.filter { it !in known }?.forEach { it.deleteRecursively() }
    }

    private fun buildDirs(home: File): List<BuildDir> =
        home.listFiles { file -> file.isDirectory }.orEmpty()
            .mapNotNull { dir ->
                val parts = dir.name.split('-', limit = 2)
                val time = parts.getOrNull(1)?.toLongOrNull()
                if (time == null) null else BuildDir(dir, parts[0], time)
            }
            .sortedByDescending { it.builtAt }
}
