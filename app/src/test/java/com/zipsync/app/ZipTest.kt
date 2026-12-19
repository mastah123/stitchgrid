package com.zipsync.app

import com.zipsync.app.safety.SecretScanner
import com.zipsync.app.zip.KeepRules
import com.zipsync.app.zip.ZipInspector
import com.zipsync.app.zip.ZipRejected
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.nio.ByteBuffer
import java.nio.ByteOrder

class ZipTest {
    @get:Rule val temp = TemporaryFolder()

    private fun zip(vararg files: Pair<String, String>) = makeZip(temp.newFile(), *files)
    private fun paths(vararg files: Pair<String, String>) = ZipInspector.inspect(zip(*files)).items.map { it.path }

    @Test fun stripsSingleWrapper() =
        assertEquals(listOf("a.txt", "src/b.txt"), paths("app/a.txt" to "1", "app/src/b.txt" to "2"))

    @Test fun keepsRootLayoutAndDotFolders() {
        assertEquals(listOf("a.txt", "src/b.txt"), paths("a.txt" to "1", "src/b.txt" to "2"))
        assertEquals(listOf(".github/x.yml"), paths(".github/x.yml" to "1"))
    }

    @Test fun rejectsDangerousEntries() {
        listOf("../x", "a/../../x", "/x", "a\\x", "C:/x", ".git/config", "a/.GIT/x").forEach {
            assertThrows(it, ZipRejected::class.java) { paths(it to "1", "ok" to "2") }
        }
        assertThrows(ZipRejected::class.java) { paths("A" to "1", "a" to "2") }
        assertThrows(ZipRejected::class.java) { paths("a" to "1", "a/b" to "2") }
        assertThrows(ZipRejected::class.java) { ZipInspector.inspect(temp.newFile().apply { writeText("no") }) }
    }

    @Test fun readsCommitMessageWithoutExtractingIt() {
        val contents = ZipInspector.inspect(zip("p/COMMIT_MESSAGE.txt" to "Hi\n", "p/a" to "1"))
        assertEquals("Hi", contents.commitMessage)
        assertEquals(listOf("a"), contents.items.map { it.path })
    }

    @Test fun readsExecutableBit() {
        val file = zip("run.sh" to "x")
        val bytes = file.readBytes()
        val buffer = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN)
        val header = (0..bytes.size - 4).first { buffer.getInt(it) == 0x02014b50 }
        bytes[header + 5] = 3
        buffer.putInt(header + 38, 0x81ED shl 16)
        file.writeBytes(bytes)
        assertTrue(ZipInspector.inspect(file).items.single().executable)
    }

    @Test fun matchesKeepRules() {
        val rules = KeepRules(listOf(".github/", "local.cfg", "*.jks"))
        listOf(".github/workflows/a.yml", "local.cfg", "keys/a.jks").forEach { assertTrue(it, rules.keeps(it)) }
        listOf(".githubx/a", "src/local.cfg.bak").forEach { assertFalse(it, rules.keeps(it)) }
    }

    @Test fun findsNewSecretsOnly() {
        val token = "ghp_" + "a".repeat(36)
        assertEquals(1, SecretScanner.scan("a.kt", token, "").size)
        assertEquals(0, SecretScanner.scan("a.kt", token, token).size)
        assertEquals(1, SecretScanner.scan("keys/release.jks", "", "").size)
    }
}
