package com.example.stitchgrid.data

import com.example.stitchgrid.domain.Anchor
import com.example.stitchgrid.domain.CraftType
import com.example.stitchgrid.domain.PaletteColor
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PatternRepositoryFolderTest {

    private val repository = PatternRepository(FakePatternDao()) { 1_000L }

    @Test
    fun `new patterns have no folder`() = runBlocking {
        val id = repository.create("A", CraftType.OTHER, 3, 3)
        assertEquals("", repository.getPattern(id)!!.folder)
    }

    @Test
    fun `a pattern can be moved to a folder and back`() = runBlocking {
        val id = repository.create("A", CraftType.OTHER, 3, 3)
        assertTrue(repository.setFolder(id, "  Gifts  "))
        assertEquals("Gifts", repository.getPattern(id)!!.folder)
        assertEquals("Gifts", repository.observeSummaries().first().single().folder)
        assertTrue(repository.setFolder(id, ""))
        assertEquals("", repository.getPattern(id)!!.folder)
    }

    @Test
    fun `moving a missing pattern reports false`() = runBlocking {
        assertFalse(repository.setFolder(99, "X"))
    }

    @Test
    fun `saving, ticking and resizing keep the folder`() = runBlocking {
        val id = repository.create("A", CraftType.OTHER, 3, 3)
        repository.setFolder(id, "Gifts")
        val cells = ShortArray(9).also { it[0] = 1 }
        repository.saveDesign(id, listOf(PaletteColor(0xFF000000.toInt(), "A")), cells, emptyList(), emptyList())
        assertEquals("Gifts", repository.getPattern(id)!!.folder)
        repository.saveProgress(id, ByteArray(2).also { it[0] = 1 })
        assertEquals("Gifts", repository.getPattern(id)!!.folder)
        repository.resize(id, 4, 4, Anchor.START, Anchor.START)
        assertEquals("Gifts", repository.getPattern(id)!!.folder)
    }

    @Test
    fun `a duplicate stays in the same folder`() = runBlocking {
        val id = repository.create("A", CraftType.OTHER, 3, 3)
        repository.setFolder(id, "Gifts")
        val copy = repository.duplicate(id, "A (copy)")!!
        assertEquals("Gifts", repository.getPattern(copy)!!.folder)
    }

    @Test
    fun `folder names are cleaned and capped`() {
        assertEquals("a b", com.example.stitchgrid.domain.PatternRules.normalizeFolder("  a \n  b "))
        assertEquals(40, com.example.stitchgrid.domain.PatternRules.normalizeFolder("x".repeat(100)).length)
    }
}
