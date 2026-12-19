package com.zipsync.app.git

import org.eclipse.jgit.api.Git
import org.eclipse.jgit.lib.Constants
import org.eclipse.jgit.transport.CredentialsProvider
import org.eclipse.jgit.transport.UsernamePasswordCredentialsProvider
import java.io.File

object GitAccess {
    fun open(folder: File): Git {
        if (!File(folder, Constants.DOT_GIT).isDirectory) {
            throw RepoException("No Git clone found in ${folder.path}")
        }
        return Git.open(folder)
    }

    fun credentials(token: String?): CredentialsProvider? =
        token?.let { UsernamePasswordCredentialsProvider("x-access-token", it) }
}
