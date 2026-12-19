package com.zipsync.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class Release24Test {
    @Test fun templates() {
        val apply = { t: String, m: String -> com.zipsync.app.model.MessageTemplate.apply(t, m, "App", "2026-12-09") }
        assertEquals("Fix it", apply("", "Fix it"))
        assertEquals("feat: Fix it", apply("feat: {message}", "Fix it"))
        assertEquals("[App] Fix it (2026-12-09)", apply("[{project}] {message} ({date})", "Fix it"))
        assertEquals("chore: Fix it", apply("chore:", "Fix it"))
    }

    @Test fun zipLinks() {
        val parse = com.zipsync.app.model.ZipLink::parse
        assertEquals("https://x.com/a.zip", parse("  https://x.com/a.zip "))
        assertEquals(null, parse("http://x.com/a.zip"))
        assertEquals(null, parse("https://"))
        assertEquals(null, parse("https://x.com/a b.zip"))
        assertEquals(null, parse("ftp://x.com/a.zip"))
        assertEquals("a.zip", com.zipsync.app.model.ZipLink.fileName("https://x.com/dl/a.zip?token=1"))
        assertEquals("download.zip", com.zipsync.app.model.ZipLink.fileName("https://x.com/"))
    }

    @Test fun buildLog() {
        val e = { sha: String, at: Long, ok: Boolean -> com.zipsync.app.model.BuildLogEntry(sha, at, at + 5, ok, 10, "1.0 (1)", 3000, if (ok) null else "boom") }
        var list = emptyList<com.zipsync.app.model.BuildLogEntry>()
        list = com.zipsync.app.model.BuildLog.add(list, e("a", 1, true))
        list = com.zipsync.app.model.BuildLog.add(list, e("b", 10, false))
        list = com.zipsync.app.model.BuildLog.add(list, e("a", 1, false))
        assertEquals(listOf("b", "a"), list.map { it.sha })
        assertFalse(list.first { it.sha == "a" }.passed)
        assertEquals(list, com.zipsync.app.model.BuildLog.decode(com.zipsync.app.model.BuildLog.encode(list)))
        assertTrue(com.zipsync.app.model.BuildLog.decode("not json").isEmpty())
        val many = (1L..40L).fold(emptyList<com.zipsync.app.model.BuildLogEntry>()) { acc, i -> com.zipsync.app.model.BuildLog.add(acc, e("s$i", i, true)) }
        assertEquals(30, many.size)
        assertEquals("s40", many.first().sha)
    }

    @Test fun muteAndTemplateSurviveSaving() {
        val p = com.zipsync.app.model.Project("1", "n", "u", "master", "/f",
            com.zipsync.app.model.ProjectSettings(messageTemplate = "fix: {message}"), pinned = true, muted = true)
        val back = com.zipsync.app.data.LibraryCodec.decodeProject(com.zipsync.app.data.LibraryCodec.encodeProject(p))
        assertEquals(p, back)
        val toggled = com.zipsync.app.data.ProjectLibrary(listOf(p)).toggleMute("1")
        assertFalse(toggled.find("1")!!.muted)
    }
}
