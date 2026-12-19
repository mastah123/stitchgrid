package com.zipsync.app

import com.zipsync.app.git.ChangePlan
import com.zipsync.app.git.ChangePlanner
import com.zipsync.app.git.ChangeType
import com.zipsync.app.git.CloneProgress
import com.zipsync.app.git.PlanApplier
import com.zipsync.app.git.Publisher
import com.zipsync.app.git.RepoException
import com.zipsync.app.git.RepoManager
import com.zipsync.app.git.SyncState
import com.zipsync.app.git.Syncer
import com.zipsync.app.model.ProjectSettings
import com.zipsync.app.safety.RiskCheck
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

class PipelineTest {
    @get:Rule val temp = TemporaryFolder()
    private lateinit var url: String
    private lateinit var work: File
    private val syncer = Syncer(null)

    @Before fun emptyRemoteAndClone() {
        val remote = temp.newFolder("remote.git")
        Git.init().setBare(true).setDirectory(remote).call().close()
        url = remote.toURI().toString()
        work = clone("work")
    }

    private fun clone(name: String) = File(temp.root, name).also {
        RepoManager(null).prepare(url, "master", it, CloneProgress({ false }) {})
    }

    private fun plan(folder: File, vararg files: Pair<String, String>, settings: ProjectSettings = ProjectSettings()): Pair<File, ChangePlan> {
        val zip = makeZip(temp.newFile(), *files)
        return zip to ChangePlanner.plan(folder, zip, ZipInspector.inspect(zip), settings)
    }

    private fun ship(folder: File, vararg files: Pair<String, String>): ChangePlan {
        assertEquals(SyncState.Ready, syncer.sync(folder, url, "master"))
        val (zip, plan) = plan(folder, *files)
        PlanApplier.commit(folder, zip, plan, "m")
        Publisher(null).push(folder, url, "master")
        return plan
    }

    @Test fun cleanExtractDeletesOldFilesButKeepsProtectedOnes() {
        ship(work, ".gitignore" to "local.properties\nout/\n", "old.txt" to "1", "same.txt" to "s", ".github/workflows/b.yml" to "w")
        File(work, "local.properties").writeText("mine")
        val plan = ship(work, ".gitignore" to "local.properties\nout/\n", "same.txt" to "s", "dir/new.txt" to "n\n",
            "local.properties" to "theirs", "out/x" to "o", "gradlew" to "#!/bin/sh\n")
        assertEquals(2, plan.count(ChangeType.ADDED))
        assertEquals(listOf("old.txt"), plan.changes.filter { it.type == ChangeType.DELETED }.map { it.path })
        assertEquals(listOf("local.properties"), plan.skipped)
        assertEquals("mine", File(work, "local.properties").readText())
        assertFalse(File(work, "old.txt").exists())
        assertTrue(File(work, ".github/workflows/b.yml").exists())
        assertTrue(File(work, "out/x").exists())
        Git.open(work).use { assertTrue(it.status().call().isClean) }
        val other = clone("check")
        assertEquals("n\n", File(other, "dir/new.txt").readText())
        assertFalse(File(other, "out/x").exists())
    }

    @Test fun planningLeavesFolderUntouched() {
        ship(work, "a.txt" to "1")
        val (_, plan) = plan(work, "b.txt" to "2")
        assertEquals(2, plan.changes.size)
        assertTrue(File(work, "a.txt").exists())
        assertFalse(File(work, "b.txt").exists())
    }

    @Test fun identicalZipHasNoChanges() {
        ship(work, "a.txt" to "1")
        assertTrue(plan(work, "a.txt" to "1").second.changes.isEmpty())
    }

    @Test fun replacesFileWithFolder() {
        ship(work, "a" to "1")
        ship(work, "a/b" to "2", "r" to "r")
        assertEquals("2", File(work, "a/b").readText())
    }

    @Test fun pullsNewerCommitsFirst() {
        ship(work, "a.txt" to "1")
        val second = clone("second")
        ship(second, "a.txt" to "2")
        assertEquals(SyncState.Ready, syncer.sync(work, url, "master"))
        assertEquals("2", File(work, "a.txt").readText())
    }

    @Test fun rejectedPushCanBeDiscarded() {
        ship(work, "a.txt" to "1")
        val second = clone("second")
        val (zip, plan) = plan(work, "a.txt" to "mine")
        PlanApplier.commit(work, zip, plan, "m")
        assertEquals(SyncState.Unpushed(false), syncer.sync(work, url, "master"))
        ship(second, "a.txt" to "theirs")
        assertThrows(RepoException::class.java) { Publisher(null).push(work, url, "master") }
        assertEquals(SyncState.Unpushed(true), syncer.sync(work, url, "master"))
        syncer.discardLocalCommits(work, "master")
        assertEquals("theirs", File(work, "a.txt").readText())
    }

    @Test fun stopsOnUncommittedChanges() {
        ship(work, "a.txt" to "1")
        File(work, "note").writeText("x")
        assertEquals(SyncState.Uncommitted(listOf("note")), syncer.sync(work, url, "master"))
        syncer.discardUncommitted(work)
        assertEquals(SyncState.Ready, syncer.sync(work, url, "master"))
    }

    @Test fun warnsAboutRisks() {
        val files = (1..30).map { "f$it" to "$it" }.toTypedArray()
        ship(work, *files)
        val (_, plan) = plan(work, ".github/workflows/x.yml" to "w", "k.pem" to "k")
        assertEquals(3, RiskCheck.warnings(plan, ProjectSettings()).size)
    }
}
