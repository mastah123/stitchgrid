package com.zipsync.app.install

import android.content.Context

/** Tells whether the app inside a downloaded APK is already installed. */
object ApkStatus {
    /** Reads the version inside an APK file. */
    @Suppress("DEPRECATION")
    fun archive(context: Context, path: String): ApkVersion? {
        val info = runCatching { context.packageManager.getPackageArchiveInfo(path, 0) }.getOrNull() ?: return null
        return ApkVersion(info.packageName, info.versionName, info.longVersionCode)
    }

    /** The installed version of an app, or null when it is not installed. */
    @Suppress("DEPRECATION")
    fun installedVersion(context: Context, packageName: String): ApkVersion? {
        val info = runCatching { context.packageManager.getPackageInfo(packageName, 0) }.getOrNull() ?: return null
        return ApkVersion(packageName, info.versionName, info.longVersionCode)
    }

    fun installed(context: Context, paths: List<String>): Boolean = paths.any { installed(context, it) }

    @Suppress("DEPRECATION")
    private fun installed(context: Context, path: String): Boolean {
        val manager = context.packageManager
        val archive = runCatching { manager.getPackageArchiveInfo(path, 0) }.getOrNull() ?: return false
        val installed = runCatching { manager.getPackageInfo(archive.packageName, 0) }.getOrNull()
        return VersionCompare.sameOrNewer(installed?.longVersionCode, archive.longVersionCode)
    }
}
