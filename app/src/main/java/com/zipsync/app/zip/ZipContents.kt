package com.zipsync.app.zip

/** A file inside the zip. [path] is relative to the project root. */
data class ZipItem(val path: String, val entryName: String, val executable: Boolean, val size: Long = 0)

data class ZipContents(val items: List<ZipItem>, val commitMessage: String?)

class ZipRejected(message: String) : Exception(message)
