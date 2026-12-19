package com.zipsync.app.build

/** A build that passed and was downloaded, but whose APK was never installed or deliberately kept. */
object SkippedBuild {
    fun skipped(old: BuildRecord?, newSha: String): Boolean =
        old != null && old.sha != newSha && old.state == BuildState.PASSED && old.apks.isNotEmpty() &&
            !old.installRequested && !old.deleteAsked

    fun note(old: BuildRecord): String = "Replaced the skipped build ${old.versionName ?: old.sha.take(7)}."
}
