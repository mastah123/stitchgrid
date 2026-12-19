package com.example.stitchgrid.data.backup

import com.example.stitchgrid.domain.CraftType
import com.example.stitchgrid.domain.Pattern
import com.example.stitchgrid.domain.ProgressBits
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BackupFormatFolderTest {

    private fun pattern(folder: String) = Pattern(
        id = 5, name = "A", craftType = CraftType.OTHER, width = 2, height = 2,
        palette = emptyList(), cells = ShortArray(4), partials = emptyList(), backstitches = emptyList(),
        progress = ProgressBits.create(4), createdAt = 1, updatedAt = 2, folder = folder,
    )

    private fun decode(text: String) = (BackupFormat.decode(text) as BackupResult.Success).patterns

    @Test
    fun `the folder survives a backup`() {
        assertEquals("Gifts", decode(BackupFormat.encode(listOf(pattern("Gifts")), 0)).single().folder)
    }

    @Test
    fun `a backup without folders still restores`() {
        val text = BackupFormat.encode(listOf(pattern("Gifts")), 0).replace(Regex(",\"folder\":\"[^\"]*\""), "")
        assertTrue(!text.contains("folder"))
        assertEquals("", decode(text).single().folder)
    }
}
