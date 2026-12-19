package com.zipsync.app.install

/** Remembers which APK was handed to Android's installer, so ZipSync can ask about deleting it on return. */
object InstallTracker {
    @Volatile
    private var requested: String? = null

    fun requested(path: String) {
        requested = path
    }

    /** Returns the APK that was handed to the installer, once. */
    fun take(): String? {
        val path = requested
        requested = null
        return path
    }
}
