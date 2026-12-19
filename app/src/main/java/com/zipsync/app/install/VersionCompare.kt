package com.zipsync.app.install

/** The version inside an APK, or of an installed app. */
data class ApkVersion(val packageName: String, val name: String?, val code: Long) {
    val label: String get() = if (name.isNullOrBlank()) "code $code" else "$name (code $code)"
}

object VersionCompare {
    /** True when the installed version is the same as, or newer than, the APK's. */
    fun sameOrNewer(installed: Long?, archive: Long?): Boolean =
        installed != null && archive != null && installed >= archive

    /** How the installed app compares with the latest downloaded build. */
    fun relation(installed: Long?, build: Long): String = when {
        installed == null -> "Not installed"
        installed < build -> "Update available"
        installed == build -> "Up to date"
        else -> "A newer version is installed"
    }
}
