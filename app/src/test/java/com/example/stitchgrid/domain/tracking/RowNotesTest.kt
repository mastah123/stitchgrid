package com.example.stitchgrid.domain.tracking

import org.junit.Assert.assertEquals
import org.junit.Test

class RowNotesTest {

    @Test
    fun `a note is added, replaced and removed`() {
        var notes = RowNotes.with(emptyMap(), 3, " increase here ")
        assertEquals(mapOf(3 to "increase here"), notes)
        notes = RowNotes.with(notes, 3, "decrease")
        assertEquals(mapOf(3 to "decrease"), notes)
        notes = RowNotes.with(notes, 3, "   ")
        assertEquals(emptyMap<Int, String>(), notes)
    }

    @Test
    fun `long notes are cut`() {
        val notes = RowNotes.with(emptyMap(), 0, "x".repeat(500))
        assertEquals(RowNotes.MAX_LENGTH, notes.getValue(0).length)
    }

    @Test
    fun `shifting moves notes and drops those outside`() {
        val notes = mapOf(0 to "a", 4 to "b", 9 to "c")
        assertEquals(mapOf(2 to "a", 6 to "b"), RowNotes.shifted(notes, 2, 8))
        assertEquals(mapOf(2 to "b", 7 to "c"), RowNotes.shifted(notes, -2, 10))
    }

    @Test
    fun `sanitizing drops bad rows and blank text`() {
        val notes = mapOf(-1 to "a", 2 to "  ", 3 to " ok ", 10 to "late")
        assertEquals(mapOf(3 to "ok"), RowNotes.sanitized(notes, 10))
    }
}
