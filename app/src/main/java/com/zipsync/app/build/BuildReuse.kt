package com.zipsync.app.build

/** Decides when a build result is already on the phone, so nothing is downloaded twice. */
object BuildReuse {
    /** True when this commit passed and every APK of it still exists. */
    fun reusable(record: BuildRecord?, sha: String, exists: (String) -> Boolean): Boolean =
        record != null && record.sha == sha && record.state == BuildState.PASSED &&
            record.apks.isNotEmpty() && record.apks.all(exists)

    /** APKs of the newest saved download for this commit. */
    fun savedApks(entries: List<ApkEntry>, sha: String): List<String> {
        val mine = entries.filter { sha.startsWith(it.sha) }
        val newest = mine.maxOfOrNull { it.builtAt } ?: return emptyList()
        return mine.filter { it.builtAt == newest }.map { it.path }
    }
}
