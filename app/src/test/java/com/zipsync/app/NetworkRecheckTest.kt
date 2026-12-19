package com.zipsync.app

import com.zipsync.app.build.BuildRecord
import com.zipsync.app.build.BuildState
import com.zipsync.app.build.SkippedBuild
import com.zipsync.app.github.GitHubError
import com.zipsync.app.github.NetworkErrors
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

class NetworkRecheckTest {
    @Test fun connectionProblemsAreRecognizedEvenWhenWrapped() {
        assertTrue(NetworkErrors.isConnection(UnknownHostException("github.com")))
        assertTrue(NetworkErrors.isConnection(SocketTimeoutException()))
        assertTrue(NetworkErrors.isConnection(RuntimeException("cannot open git-upload-pack", UnknownHostException("x"))))
    }

    @Test fun answersFromGitHubAndOtherErrorsAreNot() {
        assertFalse(NetworkErrors.isConnection(GitHubError(401, "Bad credentials")))
        assertFalse(NetworkErrors.isConnection(IOException("Stopped watching after 60 minutes.")))
        assertFalse(NetworkErrors.isConnection(IllegalStateException("x")))
        assertFalse(NetworkErrors.isConnection(null))
    }

    private fun record(sha: String, apks: List<String> = listOf("/a.apk"), installed: Boolean = false, kept: Boolean = false) =
        BuildRecord("p", "P", "o", "r", sha, 1, state = BuildState.PASSED, apks = apks, installRequested = installed, deleteAsked = kept, versionName = "0.1.0")

    @Test fun aNeverInstalledOlderBuildIsSkipped() {
        assertTrue(SkippedBuild.skipped(record("aaa"), "bbb"))
        assertEquals("Replaced the skipped build 0.1.0.", SkippedBuild.note(record("aaa")))
    }

    @Test fun installedKeptSameCommitOrEmptyBuildsAreNotSkipped() {
        assertFalse(SkippedBuild.skipped(record("aaa", installed = true), "bbb"))
        assertFalse(SkippedBuild.skipped(record("aaa", kept = true), "bbb"))
        assertFalse(SkippedBuild.skipped(record("aaa"), "aaa"))
        assertFalse(SkippedBuild.skipped(record("aaa", apks = emptyList()), "bbb"))
        assertFalse(SkippedBuild.skipped(null, "bbb"))
        assertFalse(SkippedBuild.skipped(record("aaa").copy(state = BuildState.FAILED), "bbb"))
    }
}
