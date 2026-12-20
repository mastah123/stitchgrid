package com.example.stitchgrid.data.backup

import com.example.stitchgrid.domain.CraftType
import com.example.stitchgrid.domain.Pattern
import com.example.stitchgrid.domain.ProgressBits
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BackupFormatFavoriteTest {

    private fun pattern(favorite: Boolean) = Pattern(
        id = 5, name = "A", craftType = CraftType.OTHER, width = 2, height = 2,
        palette = emptyList(), cells = ShortArray(4), partials = emptyList(), backstitches = emptyList(),
        progress = ProgressBits.create(4), createdAt = 1, updatedAt = 2, favorite = favorite,
    )

    private fun decode(text: String) = (BackupFormat.decode(text) as BackupResult.Success).patterns

    @Test
    fun `the favorite mark survives a backup`() {
        assertTrue(decode(BackupFormat.encode(listOf(pattern(true)), 0)).single().favorite)
        assertFalse(decode(BackupFormat.encode(listOf(pattern(false)), 0)).single().favorite)
    }

    @Test
    fun `an old backup without the mark restores as not a favorite`() {
        val text = BackupFormat.encode(listOf(pattern(true)), 0).replace(Regex(",\"favorite\":(true|false)"), "")
        assertTrue(!text.contains("favorite"))
        assertEquals(false, decode(text).single().favorite)
    }
}
