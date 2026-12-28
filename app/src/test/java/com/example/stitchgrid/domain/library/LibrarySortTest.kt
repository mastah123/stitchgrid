package com.example.stitchgrid.domain.library

import com.example.stitchgrid.domain.CraftType
import com.example.stitchgrid.domain.PatternSummary
import org.junit.Assert.assertEquals
import org.junit.Test

class LibrarySortTest {

    private fun p(id: Long, name: String, updated: Long = 0, created: Long = 0, done: Int = 0, fav: Boolean = false) =
        PatternSummary(
            id = id, name = name, craftType = CraftType.OTHER, width = 5, height = 5,
            createdAt = created, updatedAt = updated, stitchCount = 10, doneCount = done, favorite = fav,
        )

    private val list = listOf(
        p(1, "beta", updated = 5, created = 3, done = 2),
        p(2, "Alpha", updated = 9, created = 1, done = 8),
        p(3, "gamma", updated = 1, created = 7, done = 5),
    )

    @Test
    fun `recent puts the latest change first`() =
        assertEquals(listOf(2L, 1L, 3L), LibrarySort.RECENT.apply(list).map { it.id })

    @Test
    fun `name ignores case`() =
        assertEquals(listOf(2L, 1L, 3L), LibrarySort.NAME.apply(list).map { it.id })

    @Test
    fun `progress puts the most finished first`() =
        assertEquals(listOf(2L, 3L, 1L), LibrarySort.PROGRESS.apply(list).map { it.id })

    @Test
    fun `created puts the newest first`() =
        assertEquals(listOf(3L, 1L, 2L), LibrarySort.CREATED.apply(list).map { it.id })

    @Test
    fun `craft groups by craft then most recent`() {
        val mixed = listOf(
            p(1, "a", updated = 1).copy(craftType = CraftType.OTHER),
            p(2, "b", updated = 2).copy(craftType = CraftType.BRACELET),
            p(3, "c", updated = 3).copy(craftType = CraftType.BRACELET),
        )
        val order = LibrarySort.CRAFT.apply(mixed)
        assertEquals(listOf(3L, 2L, 1L), order.map { it.id })
    }

    @Test
    fun `favorites come first in every order`() {
        val withFavorite = list.map { if (it.id == 3L) it.copy(favorite = true) else it }
        assertEquals(3L, LibrarySort.NAME.apply(withFavorite).first().id)
        assertEquals(3L, LibrarySort.RECENT.apply(withFavorite).first().id)
    }

    @Test
    fun `unknown names fall back to recent`() {
        assertEquals(LibrarySort.RECENT, LibrarySort.fromName("nope"))
        assertEquals(LibrarySort.RECENT, LibrarySort.fromName(null))
        assertEquals(LibrarySort.NAME, LibrarySort.fromName("NAME"))
    }
}
