package com.zipsync.app.storage

import java.io.File

object FolderLink {
    /** The Android document id of a folder on the phone's main storage, or null for any other place. */
    fun documentId(path: String, root: String): String? {
        val folder = File(path).path.trimEnd('/')
        val base = File(root).path.trimEnd('/')
        return when {
            folder == base -> "primary:"
            folder.startsWith("$base/") -> "primary:" + folder.removePrefix("$base/")
            else -> null
        }
    }
}
