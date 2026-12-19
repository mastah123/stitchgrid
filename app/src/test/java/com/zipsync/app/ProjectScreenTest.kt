package com.zipsync.app

import com.zipsync.app.git.HistoryReader
import com.zipsync.app.model.AuthState
import com.zipsync.app.model.RelativeTime
import com.zipsync.app.storage.FolderLink
import org.eclipse.jgit.api.Git
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class ProjectScreenTest {
    @get:Rule
    val temp = TemporaryFolder()

    @Test
    fun relativeTimes() {
        val now = 10_000_000_000L
        assertEquals("just now", RelativeTime.format(now - 5_000, now))
        assertEquals("1 minute ago", RelativeTime.format(now - 60_000, now))
        assertEquals("11 minutes ago", RelativeTime.format(now - 11 * 60_000, now))
        assertEquals("3 hours ago", RelativeTime.format(now - 3 * 3_600_000, now))
        assertEquals("2 days ago", RelativeTime.format(now - 2 * 86_400_000, now))
        assertEquals("2 months ago", RelativeTime.format(now - 65 * 86_400_000L, now))
    }

    @Test
    fun authStates() {
        assertEquals(AuthState.OK, AuthState.fromHttp(200))
        assertEquals(AuthState.REJECTED, AuthState.fromHttp(401))
        assertEquals(AuthState.NO_ACCESS, AuthState.fromHttp(404))
        assertEquals(AuthState.UNKNOWN, AuthState.fromHttp(null))
        assertEquals(AuthState.UNKNOWN, AuthState.fromHttp(500))
    }

    @Test
    fun folderLinks() {
        assertEquals("primary:Zipship", FolderLink.documentId("/storage/emulated/0/Zipship", "/storage/emulated/0"))
        assertEquals("primary:Projects/app", FolderLink.documentId("/storage/emulated/0/Projects/app/", "/storage/emulated/0"))
        assertEquals("primary:", FolderLink.documentId("/storage/emulated/0", "/storage/emulated/0"))
        assertNull(FolderLink.documentId("/sdcard2/Zipship", "/storage/emulated/0"))
    }

    @Test
    fun historyCountsLinesAndAuthor() {
        val folder = temp.newFolder()
        Git.init().setDirectory(folder).call().use { git ->
            File(folder, "a.txt").writeText("one\ntwo\nthree\n")
            git.add().addFilepattern(".").call()
            git.commit().setMessage("first").setAuthor("Ana", "ana@example.com").setCommitter("Ana", "ana@example.com").call()
            File(folder, "a.txt").writeText("one\nTWO\nthree\nfour\n")
            git.add().addFilepattern(".").call()
            git.commit().setMessage("second").setAuthor("Ana", "ana@example.com").setCommitter("Ana", "ana@example.com").call()
        }
        val entries = HistoryReader.read(folder, "master")
        assertEquals(listOf("second", "first"), entries.map { it.message })
        assertEquals("Ana", entries[0].author)
        assertEquals(2, entries[0].added)
        assertEquals(1, entries[0].removed)
        assertEquals(3, entries[1].added)
        assertEquals(0, entries[1].removed)
    }
}
