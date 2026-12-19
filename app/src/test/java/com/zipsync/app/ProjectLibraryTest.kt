package com.zipsync.app

import com.zipsync.app.data.LibraryCodec
import com.zipsync.app.data.ProjectLibrary
import com.zipsync.app.model.CommitMode
import com.zipsync.app.model.Project
import com.zipsync.app.model.ProjectSettings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ProjectLibraryTest {
    private fun project(id: String) = Project(id, "P$id", "https://github.com/me/$id.git", "master", "/s/$id")
    private val three = ProjectLibrary().save(project("a")).save(project("b")).save(project("c"))

    @Test fun savingOpensAndSelects() {
        assertEquals(listOf("a", "b", "c"), three.openIds)
        assertEquals("c", three.activeId)
    }

    @Test fun closingActiveSelectsNeighbour() {
        assertEquals("c", three.open("b").close("b").activeId)
        assertEquals("b", three.close("c").activeId)
        assertNull(three.close("a").close("b").close("c").activeId)
    }

    @Test fun editingKeepsOneCopy() {
        val edited = three.save(project("a").copy(name = "New"))
        assertEquals(3, edited.projects.size)
        assertEquals("New", edited.active?.name)
    }

    @Test fun removingClosesTab() {
        val left = three.remove("c")
        assertEquals(2, left.projects.size)
        assertEquals(listOf("a", "b"), left.openIds)
    }

    @Test fun readsLibrarySavedByOlderVersion() {
        val old = """{"projects":[{"id":"a","name":"A","repoUrl":"u","branch":"master","folder":"/s/a"}],"openIds":["a"]}"""
        assertEquals(ProjectSettings(), LibraryCodec.decode(old).active?.settings)
    }

    @Test fun keepsSettings() {
        val settings = ProjectSettings(CommitMode.AUTO, false, listOf("x/"), "msg", 3, 4)
        val library = ProjectLibrary().save(project("a").copy(settings = settings))
        assertEquals(settings, LibraryCodec.decode(LibraryCodec.encode(library)).active?.settings)
    }

    @Test fun survivesRoundTrip() {
        val library = three.close("a")
        assertEquals(library, LibraryCodec.decode(LibraryCodec.encode(library)))
    }

    @Test fun pinnedTabsComeFirst() {
        val pinned = three.togglePin("c")
        assertEquals(listOf("c", "a", "b"), pinned.openIds)
        assertEquals(listOf("c", "a", "b"), pinned.togglePin("c").openIds)
    }

    @Test fun movesTabsWithinTheirGroup() {
        assertEquals(listOf("b", "a", "c"), three.move("a", 1).openIds)
        assertEquals(three.openIds, three.move("a", -1).openIds)
        assertEquals(three.openIds, three.togglePin("a").move("a", 1).openIds)
    }

    @Test fun keepsPinnedThroughSaving() {
        val library = three.togglePin("b")
        assertEquals(library, LibraryCodec.decode(LibraryCodec.encode(library)))
    }
}
