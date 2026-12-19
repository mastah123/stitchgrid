package com.zipsync.app

import com.zipsync.app.git.CloneProgress
import com.zipsync.app.git.ErrorText
import com.zipsync.app.git.RepoException
import com.zipsync.app.git.RepoManager
import org.eclipse.jgit.api.Git
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class RepoManagerTest {
    @get:Rule val temp = TemporaryFolder()
    private val manager = RepoManager(null)
    private fun monitor(cancelled: Boolean = false) = CloneProgress({ cancelled }) {}

    private fun remote(): String {
        val dir = temp.newFolder("remote")
        Git.init().setDirectory(dir).call().use { git ->
            git.repository.updateRef("HEAD").link("refs/heads/master")
            File(dir, "a.txt").writeText("hello")
            git.add().addFilepattern(".").call()
            git.commit().setMessage("first").setAuthor("t", "t@t").setCommitter("t", "t@t").setSign(false).call()
        }
        return dir.toURI().toString()
    }

    @Test fun clonesThenReusesTheClone() {
        val url = remote()
        val target = File(temp.root, "work")
        manager.prepare(url, "master", target, monitor())
        File(target, "mine.txt").writeText("keep")
        manager.prepare(url, "master", target, monitor())
        assertTrue(File(target, "mine.txt").exists())
        val status = manager.status(target)
        assertEquals("master", status.branch)
        assertEquals("first", status.lastCommit)
        assertEquals(1, status.changedFiles)
    }

    @Test fun leavesNonEmptyFolderAlone() {
        val target = temp.newFolder("full")
        File(target, "photo.jpg").writeText("x")
        assertThrows(RepoException::class.java) { manager.prepare(remote(), "master", target, monitor()) }
        assertTrue(File(target, "photo.jpg").exists())
    }

    @Test fun reportsMissingBranch() {
        val target = File(temp.root, "nobranch")
        assertThrows(RepoException::class.java) { manager.prepare(remote(), "nope", target, monitor()) }
        assertFalse(target.exists())
    }

    @Test fun rejectsCloneOfAnotherRepo() {
        val url = remote()
        val target = File(temp.root, "work")
        manager.prepare(url, "master", target, monitor())
        assertThrows(RepoException::class.java) {
            manager.prepare("https://github.com/me/other.git", "master", target, monitor())
        }
    }

    @Test fun cancelledCloneCleansUp() {
        val target = temp.newFolder("cancel")
        assertThrows(RepoException::class.java) { manager.prepare(remote(), "master", target, monitor(true)) }
        assertTrue(target.exists())
        assertEquals(0, target.list()!!.size)
    }

    @Test fun preparesEmptyRemote() {
        val dir = temp.newFolder("empty")
        Git.init().setBare(true).setDirectory(dir).call().close()
        val target = File(temp.root, "fresh")
        manager.prepare(dir.toURI().toString(), "master", target, monitor())
        assertEquals("master", manager.status(target).branch)
    }

    @Test fun errorsHideTheToken() {
        assertEquals("bad *** here", ErrorText.describe(Exception("bad abc123 here"), "abc123"))
    }
}
