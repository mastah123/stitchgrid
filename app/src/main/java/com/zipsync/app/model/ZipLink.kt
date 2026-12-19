package com.zipsync.app.model

/** Checks the link a person types to import a zip from. Only secure (https) links are accepted. */
object ZipLink {
    /** The cleaned link, or null when it is not an https link with a host. */
    fun parse(text: String): String? {
        val link = text.trim()
        if (link.any { it.isWhitespace() }) return null
        val rest = link.removePrefix("https://").takeIf { link.startsWith("https://", ignoreCase = true) } ?: return null
        val host = rest.substringBefore('/').substringBefore('?').substringBefore('#').substringAfter('@')
        return if (host.isNotBlank() && host.any { it.isLetterOrDigit() }) link else null
    }

    /** A file name for the download, taken from the end of the link path. */
    fun fileName(link: String): String {
        val path = link.substringAfter("://").substringAfter('/', "").substringBefore('?').substringBefore('#')
        val last = path.substringAfterLast('/').trim()
        return last.ifBlank { "download.zip" }
    }
}
