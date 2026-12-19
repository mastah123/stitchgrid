package com.zipsync.app

import com.zipsync.app.build.ApkCleaner
import com.zipsync.app.install.VersionCompare
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class ApkCleanerTest {
    @get:Rule
    val temp = TemporaryFolder()

    private fun apk(root: File, project: String, build: String, bytes: Int): File {
        val dir = File(root, "artifacts/$project/$build").apply { mkdirs() }
        return File(dir, "app.apk").apply { writeBytes(ByteArray(bytes)) }
    }

    @Test
    fun deleteFilesRemovesTheApkAndItsEmptyFolder() {
        val root = temp.newFolder()
        val file = apk(root, "p1", "abc-1", 100)
        val result = ApkCleaner.deleteFiles(listOf(file.path, File(root, "missing.apk").path))
        assertEquals(1, result.files)
        assertEquals(100L, result.bytes)
        assertFalse(file.exists())
        assertFalse(file.parentFile.exists())
    }

    @Test
    fun clearProjectRemovesOnlyThatProject() {
        val root = temp.newFolder()
        apk(root, "p1", "abc-1", 10)
        apk(root, "p1", "def-2", 20)
        val other = apk(root, "p2", "abc-1", 30)
        val result = ApkCleaner.clearProject(root, "p1")
        assertEquals(2, result.files)
        assertEquals(30L, result.bytes)
        assertTrue(File(root, "artifacts/p1").listFiles().orEmpty().isEmpty())
        assertTrue(other.exists())
    }

    @Test
    fun clearProjectWithNothingDownloadedIsEmpty() {
        assertEquals(0, ApkCleaner.clearProject(temp.newFolder(), "none").files)
    }

    @Test
    fun describesWhatWasDeleted() {
        assertEquals("Deleted 1 APK (1.0 MB).", ApkCleaner.describe(ApkCleaner.Result(1, 1_048_576)))
        assertEquals("Deleted 2 APKs (0.0 MB).", ApkCleaner.describe(ApkCleaner.Result(2, 0)))
        assertEquals("The APK was already gone.", ApkCleaner.describe(ApkCleaner.Result(0, 0)))
    }

    @Test
    fun installedVersionComparison() {
        assertTrue(VersionCompare.sameOrNewer(9, 9))
        assertTrue(VersionCompare.sameOrNewer(10, 9))
        assertFalse(VersionCompare.sameOrNewer(8, 9))
        assertFalse(VersionCompare.sameOrNewer(null, 9))
        assertFalse(VersionCompare.sameOrNewer(9, null))
    }
}
