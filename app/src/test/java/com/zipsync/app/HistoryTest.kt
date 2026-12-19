package com.zipsync.app

import com.zipsync.app.git.ChangePlanner
import com.zipsync.app.git.CloneProgress
import com.zipsync.app.git.HistoryReader
import com.zipsync.app.git.PlanApplier
import com.zipsync.app.git.Publisher
import com.zipsync.app.git.RepoException
import com.zipsync.app.git.RepoManager
import com.zipsync.app.git.Reverter
import com.zipsync.app.model.ProjectSettings
import com.zipsync.app.zip.ZipInspector
import org.eclipse.jgit.api.Git
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class HistoryTest {
    @get:Rule val temp = TemporaryFolder()
    private lateinit var url: String
    private lateinit var work: File

    @Before fun setUp() {
        val remote = temp.newFolder("remote.git")
        Git.init().setBare(true).setDirectory(remote).call().close()
        url = remote.toURI().toString()
        work = clone("work")
    }

    private fun clone(name: String) = File(temp.root, name).also {
        RepoManager(null).prepare(url, "master", it, CloneProgress({ false }) {})
    }

    private fun commit(folder: File, message: String, push: Boolean, vararg files: Pair<String, String>) {
        val zip = makeZip(temp.newFile(), *files)
        val plan = ChangePlanner.plan(folder, zip, ZipInspector.inspect(zip), ProjectSettings())
        PlanApplier.commit(folder, zip, plan, message)
        if (push) Publisher(null).push(folder, url, "master")
    }

    @Test fun marksUnpushedCommits() {
        commit(work, "one", true, "a" to "1")
        commit(work, "two", false, "a" to "2")
        val history = HistoryReader.read(work, "master")
        assertEquals(listOf("two", "one"), history.map { it.message })
        assertEquals(listOf(false, true), history.map { it.pushed })
    }

    @Test fun emptyRepositoryHasNoHistory() = assertTrue(HistoryReader.read(work, "master").isEmpty())

    @Test fun undoRestoresFilesAndCanBePushed() {
        commit(work, "one", true, "a" to "1", "gone" to "x")
        commit(work, "two", true, "a" to "2", "b" to "new")
        Reverter.undoLatest(work)
        assertEquals("1", File(work, "a").readText())
        assertEquals("x", File(work, "gone").readText())
        assertFalse(File(work, "b").exists())
        Git.open(work).use { assertTrue(it.status().call().isClean) }
        assertEquals("Revert \"two\"", HistoryReader.read(work, "master").first().message)
        Publisher(null).push(work, url, "master")
        assertEquals("1", File(clone("check"), "a").readText())
    }

    @Test fun undoRefusesUnsafeStates() {
        commit(work, "one", true, "a" to "1")
        assertThrows(RepoException::class.java) { Reverter.undoLatest(work) }
        commit(work, "two", true, "a" to "2")
        File(work, "note").writeText("x")
        assertThrows(RepoException::class.java) { Reverter.undoLatest(work) }
    }
}
