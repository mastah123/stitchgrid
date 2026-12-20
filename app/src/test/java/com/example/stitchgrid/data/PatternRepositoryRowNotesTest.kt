package com.example.stitchgrid.data

import com.example.stitchgrid.domain.Anchor
import com.example.stitchgrid.domain.CraftType
import com.example.stitchgrid.domain.ProgressBits
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PatternRepositoryRowNotesTest {

    private val repository = PatternRepository(FakePatternDao()) { 1_000L }

    @Test
    fun `a row note is saved and removed`() = runBlocking {
        val id = repository.create("A", CraftType.OTHER, 4, 6)
        assertTrue(repository.setRowNote(id, 2, "switch color"))
        assertEquals(mapOf(2 to "switch color"), repository.getPattern(id)!!.rowNotes)
        assertTrue(repository.setRowNote(id, 2, ""))
        assertEquals(emptyMap<Int, String>(), repository.getPattern(id)!!.rowNotes)
    }

    @Test
    fun `a row outside the grid or a missing pattern is refused`() = runBlocking {
        val id = repository.create("A", CraftType.OTHER, 4, 6)
        assertFalse(repository.setRowNote(id, 6, "x"))
        assertFalse(repository.setRowNote(id, -1, "x"))
        assertFalse(repository.setRowNote(99, 0, "x"))
    }

    @Test
    fun `ticking stitches keeps the notes`() = runBlocking {
        val id = repository.create("A", CraftType.OTHER, 4, 6)
        repository.setRowNote(id, 1, "keep")
        repository.saveProgress(id, ProgressBits.create(24))
        assertEquals(mapOf(1 to "keep"), repository.getPattern(id)!!.rowNotes)
    }

    @Test
    fun `resizing moves notes with their rows`() = runBlocking {
        val id = repository.create("A", CraftType.OTHER, 4, 6)
        repository.setRowNote(id, 1, "keep")
        repository.setRowNote(id, 5, "last")
        repository.resize(id, 4, 8, Anchor.END, Anchor.END)
        assertEquals(mapOf(3 to "keep", 7 to "last"), repository.getPattern(id)!!.rowNotes)
    }
}
