package com.zipsync.app

import com.zipsync.app.build.ApkEntry
import com.zipsync.app.build.BuildRecord
import com.zipsync.app.build.BuildReuse
import com.zipsync.app.build.BuildState
import com.zipsync.app.git.ChangePlanner
import com.zipsync.app.git.CloneProgress
import com.zipsync.app.git.GitIdentity
import com.zipsync.app.git.PlanApplier
import com.zipsync.app.git.RepoManager
import com.zipsync.app.git.Reverter
import com.zipsync.app.github.GitHubParser
import com.zipsync.app.model.ProjectSettings
import com.zipsync.app.zip.ZipInspector
import org.eclipse.jgit.api.Git
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class IdentityTest {
    @get:Rule val temp = TemporaryFolder()
    private val octo = GitIdentity.forAccount("octo", 42)

    private fun clone(): File {
        val remote = temp.newFolder("remote.git")
        Git.init().setBare(true).setDirectory(remote).call().close()
        return File(temp.root, "work").also {
            RepoManager(null).prepare(remote.toURI().toString(), "master", it, CloneProgress({ false }) {})
        }
    }

    private fun commit(work: File, identity: GitIdentity?, vararg files: Pair<String, String>) {
        val zip = makeZip(temp.newFile(), *files)
        val plan = ChangePlanner.plan(work, zip, ZipInspector.inspect(zip), ProjectSettings())
        if (identity == null) PlanApplier.commit(work, zip, plan, "m") else PlanApplier.commit(work, zip, plan, "m", identity)
    }

    private fun author(work: File) = Git.open(work).use { git ->
        git.log().call().first().authorIdent.let { it.name to it.emailAddress }
    }

    @Test fun buildsNoReplyIdentity() {
        assertEquals(GitIdentity("octo", "42+octo@users.noreply.github.com"), octo)
        assertEquals("ZipSync", GitIdentity.DEFAULT.name)
    }

    @Test fun readsAccountFromGitHub() {
        val account = GitHubParser.account("""{"login":"octo","id":42,"name":null}""")
        assertEquals("octo", account.login)
        assertEquals(42L, account.id)
    }

    @Test fun commitsUseTheAccount() {
        val work = clone()
        commit(work, octo, "a" to "1")
        assertEquals("octo" to "42+octo@users.noreply.github.com", author(work))
        commit(work, null, "a" to "2")
        assertEquals("ZipSync" to "zipship@localhost", author(work))
    }

    @Test fun undoUsesTheAccount() {
        val work = clone()
        commit(work, octo, "a" to "1")
        commit(work, octo, "a" to "2")
        Reverter.undoLatest(work, octo)
        assertEquals("octo", author(work).first)
    }

    private fun record(state: BuildState, sha: String = "abc1234def", apks: List<String> = listOf("/x.apk")) =
        BuildRecord("p", "P", "o", "r", sha, 1, state = state, apks = apks)

    @Test fun reusesOnlyAFinishedDownload() {
        val here = { _: String -> true }
        assertTrue(BuildReuse.reusable(record(BuildState.PASSED), "abc1234def", here))
        assertFalse(BuildReuse.reusable(record(BuildState.PASSED), "other", here))
        assertFalse(BuildReuse.reusable(record(BuildState.FAILED), "abc1234def", here))
        assertFalse(BuildReuse.reusable(record(BuildState.PASSED, apks = emptyList()), "abc1234def", here))
        assertFalse(BuildReuse.reusable(record(BuildState.PASSED), "abc1234def") { false })
        assertFalse(BuildReuse.reusable(null, "abc1234def", here))
    }

    @Test fun findsSavedApksForACommit() {
        val entries = listOf(ApkEntry("/old.apk", "abc1234", 1), ApkEntry("/new.apk", "abc1234", 5), ApkEntry("/other.apk", "fff0000", 9))
        assertEquals(listOf("/new.apk"), BuildReuse.savedApks(entries, "abc1234def5678"))
        assertTrue(BuildReuse.savedApks(entries, "123").isEmpty())
    }
}
