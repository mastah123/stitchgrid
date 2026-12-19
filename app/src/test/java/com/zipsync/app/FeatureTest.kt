package com.zipsync.app

import com.zipsync.app.build.ApkHistory
import com.zipsync.app.data.Backup
import com.zipsync.app.data.BackupCodec
import com.zipsync.app.data.BackupMerger
import com.zipsync.app.data.ProjectLibrary
import com.zipsync.app.model.CommitMode
import com.zipsync.app.model.Project
import com.zipsync.app.model.ProjectSettings
import com.zipsync.app.zip.ProjectMatcher
import com.zipsync.app.zip.ZipInspector
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class FeatureTest {
    @get:Rule val temp = TemporaryFolder()
    private val url = "https://github.com/me/a.git"

    @Test fun scoresSharedFiles() {
        assertEquals(100, ProjectMatcher.score(setOf("a", "b"), setOf("a", "b")))
        assertEquals(0, ProjectMatcher.score(setOf("a"), setOf("b")))
        assertEquals(0, ProjectMatcher.score(emptySet(), setOf("b")))
    }

    @Test fun suggestsOnlyAClearWinner() {
        assertEquals("x", ProjectMatcher.suggest(mapOf("x" to 90, "y" to 20)))
        assertEquals("x", ProjectMatcher.suggest(mapOf("x" to 60)))
        assertNull(ProjectMatcher.suggest(mapOf("x" to 90, "y" to 80)))
        assertNull(ProjectMatcher.suggest(mapOf("x" to 40)))
        assertNull(ProjectMatcher.suggest(emptyMap()))
    }

    @Test fun listsZipPathsWithoutWrapperOrMessageFile() {
        val zip = makeZip(temp.newFile(), "app/a" to "1", "app/b/c" to "2", "app/COMMIT_MESSAGE.txt" to "m")
        assertEquals(setOf("a", "b/c"), ZipInspector.quickPaths(zip))
        assertEquals(emptySet<String>(), ZipInspector.quickPaths(temp.newFile().apply { writeText("x") }))
    }

    @Test fun backupRoundTripsWithoutSecrets() {
        val project = Project("1", "A", url, "master", "/s/a", ProjectSettings(CommitMode.AUTO, false, listOf("x/"), "m", 3, 4), true)
        val text = BackupCodec.encode(ProjectLibrary().save(project), true)
        val backup = BackupCodec.decode(text)
        assertEquals(listOf(project), backup.projects)
        assertTrue(backup.downloadOnMobile)
        assertFalse(text.contains("token", ignoreCase = true))
    }

    @Test fun rejectsForeignBackups() {
        listOf("{}", "nonsense", """{"app":"Other","format":1,"projects":[]}""", """{"app":"ZipSync","format":9,"projects":[]}""")
            .forEach { assertThrows(it, IllegalArgumentException::class.java) { BackupCodec.decode(it) } }
    }

    @Test fun mergeSkipsInvalidAndUpdatesExisting() {
        val good = Project("1", "A", url, "master", "/s/a")
        val bad = Project("2", "B", "https://github.com/me/b.git", "master", "/etc")
        val first = BackupMerger.merge(ProjectLibrary(), Backup(listOf(good, bad), false), "/s")
        assertEquals(1, first.added)
        assertEquals(1, first.skipped.size)
        val second = BackupMerger.merge(first.library, Backup(listOf(good.copy(name = "New")), false), "/s")
        assertEquals(1, second.updated)
        assertEquals("New", second.library.projects.single().name)
    }

    @Test fun keepsOnlyNewestBuilds() {
        val home = File(temp.root, "artifacts/p")
        listOf("aaa1111-100", "bbb2222-200", "ccc3333-300", "ddd4444-400").forEach {
            File(home, "$it/x").mkdirs()
            File(home, "$it/x/app.apk").writeText(it)
        }
        File(home, "junk").mkdirs()
        ApkHistory.prune(home)
        assertEquals(listOf("ddd4444", "ccc3333", "bbb2222"), ApkHistory.list(temp.root, "p").map { it.sha })
        assertFalse(File(home, "junk").exists())
        assertFalse(File(home, "aaa1111-100").exists())
    }
}
