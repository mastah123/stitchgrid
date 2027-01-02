package com.example.stitchgrid.domain.library

import com.example.stitchgrid.domain.CraftType
import com.example.stitchgrid.domain.PatternSummary
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class LibraryFilterTest {

    private fun summary(id: Long, name: String, folder: String = "") = PatternSummary(
        id = id, name = name, craftType = CraftType.OTHER, width = 5, height = 5,
        createdAt = 0, updatedAt = 0, stitchCount = 0, doneCount = 0, folder = folder,
    )

    private val patterns = listOf(
        summary(1, "Red Heart", "Gifts"),
        summary(2, "Blue Bird", "birds"),
        summary(3, "Heart Bird"),
        summary(4, "Cactus", "Gifts"),
    )

    @Test
    fun `folders are unique and sorted ignoring case`() {
        assertEquals(listOf("birds", "Gifts"), LibraryFilter.folders(patterns))
    }

    @Test
    fun `blank query keeps everything`() {
        assertEquals(listOf(1L, 2L, 3L, 4L), LibraryFilter.apply(patterns, "  ", null).map { it.id })
    }

    @Test
    fun `search ignores case and needs every word`() {
        assertEquals(listOf(1L, 3L), LibraryFilter.apply(patterns, "heart", null).map { it.id })
        assertEquals(listOf(3L), LibraryFilter.apply(patterns, "BIRD heart", null).map { it.id })
    }

    @Test
    fun `search also matches the folder name`() {
        assertEquals(listOf(1L, 4L), LibraryFilter.apply(patterns, "gifts", null).map { it.id })
    }

    @Test
    fun `folder filter limits the list`() {
        assertEquals(listOf(1L, 4L), LibraryFilter.apply(patterns, "", "Gifts").map { it.id })
        assertEquals(listOf(3L), LibraryFilter.apply(patterns, "", LibraryFilter.UNFILED).map { it.id })
    }

    @Test
    fun `folder filter and search work together`() {
        assertEquals(listOf(1L), LibraryFilter.apply(patterns, "heart", "Gifts").map { it.id })
    }

    @Test
    fun `no match gives an empty list`() {
        assertEquals(emptyList<PatternSummary>(), LibraryFilter.apply(patterns, "zebra", null))
    }

    @Test
    fun `a folder that no longer exists falls back to all`() {
        assertNull(LibraryFilter.validFolder("Gone", patterns))
        assertEquals("Gifts", LibraryFilter.validFolder("Gifts", patterns))
    }

    @Test
    fun `no folder filter is only valid while both kinds exist`() {
        assertEquals(LibraryFilter.UNFILED, LibraryFilter.validFolder(LibraryFilter.UNFILED, patterns))
        assertNull(LibraryFilter.validFolder(LibraryFilter.UNFILED, patterns.filter { it.folder.isNotBlank() }))
        assertNull(LibraryFilter.validFolder(LibraryFilter.UNFILED, patterns.filter { it.folder.isBlank() }))
    }

    @Test
    fun `favorites only keeps favorites`() {
        val list = patterns.map { if (it.id == 2L) it.copy(favorite = true) else it }
        assertEquals(listOf(2L), LibraryFilter.apply(list, "", null, favoritesOnly = true).map { it.id })
        assertEquals(4, LibraryFilter.apply(list, "", null).size)
    }

    @Test
    fun `crafts limit the list and none means all`() {
        val mixed = listOf(
            summary(1, "A").copy(craftType = CraftType.BRACELET),
            summary(2, "B"),
            summary(3, "C").copy(craftType = CraftType.BRACELET),
        )
        assertEquals(listOf(1L, 3L), LibraryFilter.apply(mixed, "", null, crafts = setOf(CraftType.BRACELET)).map { it.id })
        assertEquals(listOf(1L, 2L, 3L), LibraryFilter.apply(mixed, "", null, crafts = emptySet()).map { it.id })
        assertEquals(listOf(2L), LibraryFilter.apply(mixed, "", null, crafts = setOf(CraftType.OTHER)).map { it.id })
    }

    @Test
    fun `hand made folders are listed with the ones of the patterns`() {
        val list = listOf(summary(1, "A", "Zoo"))
        assertEquals(listOf("Baby", "Zoo"), LibraryFilter.allFolders(list, setOf("Baby", "Zoo", " ")))
    }
}
