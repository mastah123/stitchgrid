package com.zipsync.app

import com.zipsync.app.git.Branches
import com.zipsync.app.git.RepoException
import org.eclipse.jgit.api.Git
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class BranchesTest {
    @get:Rule val temp = TemporaryFolder()

    private fun commit(git: Git, file: String, text: String) {
        File(git.repository.workTree, file).writeText(text)
        git.add().addFilepattern(".").call()
        git.commit().setMessage("add $file").setAuthor("t", "t@t").setCommitter("t", "t@t").setSign(false).call()
    }

    private fun setup(): Pair<File, String> {
        val remote = temp.newFolder("remote")
        Git.init().setDirectory(remote).call().use { git ->
            git.repository.updateRef("HEAD").link("refs/heads/master")
            commit(git, "a.txt", "1")
            git.branchCreate().setName("dev").call()
            git.checkout().setName("dev").call()
            commit(git, "dev.txt", "2")
            git.checkout().setName("master").call()
        }
        val url = remote.toURI().toString()
        val work = File(temp.root, "work")
        Git.cloneRepository().setURI(url).setDirectory(work).setBranch("master").call().close()
        return work to url
    }

    @Test fun listsAndSwitches() {
        val (work, url) = setup()
        val branches = Branches(null)
        assertEquals(listOf("dev", "master"), branches.list(work, url))
        branches.switch(work, url, "dev")
        assertTrue(File(work, "dev.txt").exists())
        Git.open(work).use { assertEquals("dev", it.repository.branch) }
        branches.switch(work, url, "master")
        assertTrue(!File(work, "dev.txt").exists())
    }

    @Test fun refusesWithUncommittedFiles() {
        val (work, url) = setup()
        File(work, "new.txt").writeText("x")
        assertThrows(RepoException::class.java) { Branches(null).switch(work, url, "dev") }
    }

    @Test fun refusesWithUnpushedCommitsAndUnknownBranch() {
        val (work, url) = setup()
        Git.open(work).use { commit(it, "local.txt", "y") }
        assertThrows(RepoException::class.java) { Branches(null).switch(work, url, "dev") }
        val (work2, url2) = setup2()
        assertThrows(RepoException::class.java) { Branches(null).switch(work2, url2, "nope") }
    }

    private fun setup2(): Pair<File, String> {
        val remote = temp.newFolder("remote2")
        Git.init().setDirectory(remote).call().use { git ->
            git.repository.updateRef("HEAD").link("refs/heads/master")
            commit(git, "a.txt", "1")
        }
        val url = remote.toURI().toString()
        val work = File(temp.root, "work2")
        Git.cloneRepository().setURI(url).setDirectory(work).setBranch("master").call().close()
        return work to url
    }
}
