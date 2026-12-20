package com.example.stitchgrid.data.backup

import com.example.stitchgrid.domain.CraftType
import com.example.stitchgrid.domain.Pattern
import com.example.stitchgrid.domain.ProgressBits
import org.junit.Assert.assertEquals
import org.junit.Test

class BackupFormatRowNotesTest {

    private fun pattern(notes: Map<Int, String>) = Pattern(
        id = 5, name = "A", craftType = CraftType.OTHER, width = 2, height = 3,
        palette = emptyList(), cells = ShortArray(6), partials = emptyList(), backstitches = emptyList(),
        progress = ProgressBits.create(6), createdAt = 1, updatedAt = 2, rowNotes = notes,
    )

    private fun decode(text: String) = (BackupFormat.decode(text) as BackupResult.Success).patterns

    @Test
    fun `row notes survive a backup`() {
        val notes = mapOf(0 to "first", 2 to "last")
        assertEquals(notes, decode(BackupFormat.encode(listOf(pattern(notes)), 0)).single().rowNotes)
    }

    @Test
    fun `notes for rows outside the grid are dropped`() {
        val text = BackupFormat.encode(listOf(pattern(mapOf(1 to "ok", 7 to "gone"))), 0)
        assertEquals(mapOf(1 to "ok"), decode(text).single().rowNotes)
    }

    @Test
    fun `an old backup without notes restores with none`() {
        val text = BackupFormat.encode(listOf(pattern(mapOf(1 to "x"))), 0).replace(Regex(",\"rowNotes\":\\{[^}]*\\}"), "")
        assertEquals(false, text.contains("rowNotes"))
        assertEquals(emptyMap<Int, String>(), decode(text).single().rowNotes)
    }
}
