package com.zipsync.app.git

import org.eclipse.jgit.storage.file.WindowCacheConfig
import java.io.File

object GitEnvironment {
    /** JGit expects a desktop Java runtime; this adapts the parts Android lacks. */
    fun prepare(homeDir: File) {
        System.setProperty("user.home", homeDir.absolutePath)
        WindowCacheConfig().apply { setExposeStatsViaJmx(false) }.install()
    }
}
