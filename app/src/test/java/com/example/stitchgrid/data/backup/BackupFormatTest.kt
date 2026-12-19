package com.example.stitchgrid.data.backup

import com.example.stitchgrid.domain.Backstitch
import com.example.stitchgrid.domain.CraftType
import com.example.stitchgrid.domain.PaletteColor
import com.example.stitchgrid.domain.PartialKind
import com.example.stitchgrid.domain.PartialStitch
import com.example.stitchgrid.domain.Pattern
import com.example.stitchgrid.domain.ProgressBits
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BackupFormatTest {

    private val palette = listOf(PaletteColor(0xFFFF0000.toInt(), "A", "Red", "DMC", "666"), PaletteColor(0xFF00FF00.toInt(), "B"))

    private fun pattern(name: String = "Fox", id: Long = 7): Pattern {
        val progress = ProgressBits.create(6).also { ProgressBits.set(it, 0, true) }
        return Pattern(
            id, name, CraftType.BEADING, 3, 2, palette, shortArrayOf(1, 2, 0, 0, 0, 2),
            listOf(PartialStitch(2, 0, PartialKind.QUARTER_TOP_LEFT, 1)),
            listOf(Backstitch(0, 0, 3, 2, 0, done = true)),
            progress, 100, 200,
        )
    }

    private fun failure(text: String) = (BackupFormat.decode(text) as BackupResult.Failure).error

    @Test
    fun `a pattern survives a round trip`() {
        val text = BackupFormat.encode(listOf(pattern()), 999)
        val result = BackupFormat.decode(text) as BackupResult.Success
        val p = result.patterns.single()
        assertEquals(0L, p.id)
        assertEquals("Fox", p.name)
        assertEquals(CraftType.BEADING, p.craftType)
        assertEquals(3, p.width)
        assertEquals(2, p.height)
        assertEquals(palette, p.palette)
        assertArrayEquals(pattern().cells, p.cells)
        assertEquals(pattern().partials, p.partials)
        assertEquals(pattern().backstitches, p.backstitches)
        assertEquals(1, p.doneCount)
        assertEquals(100L, p.createdAt)
        assertEquals(200L, p.updatedAt)
    }

    @Test
    fun `several patterns keep their order`() {
        val text = BackupFormat.encode(listOf(pattern("A"), pattern("B"), pattern("C")), 1)
        assertEquals(listOf("A", "B", "C"), (BackupFormat.decode(text) as BackupResult.Success).patterns.map { it.name })
    }

    @Test
    fun `an empty backup is valid`() {
        assertTrue((BackupFormat.decode(BackupFormat.encode(emptyList(), 1)) as BackupResult.Success).patterns.isEmpty())
    }

    @Test
    fun `the file names its format and version`() {
        val text = BackupFormat.encode(listOf(pattern()), 1)
        assertTrue(text.contains("\"format\":\"stitchgrid\""))
        assertTrue(text.contains("\"version\":${BackupFormat.VERSION}"))
    }

    @Test
    fun `things that are not backups are refused`() {
        assertEquals(BackupError.NOT_A_BACKUP, failure("hello"))
        assertEquals(BackupError.NOT_A_BACKUP, failure("[1,2]"))
        assertEquals(BackupError.NOT_A_BACKUP, failure("{\"format\":\"other\",\"version\":1}"))
    }

    @Test
    fun `a newer version is refused with its own error`() {
        assertEquals(BackupError.NEWER_VERSION, failure("{\"format\":\"stitchgrid\",\"version\":${BackupFormat.VERSION + 1}}"))
    }

    @Test
    fun `a missing or bad version is corrupt`() {
        assertEquals(BackupError.CORRUPT, failure("{\"format\":\"stitchgrid\"}"))
        assertEquals(BackupError.CORRUPT, failure("{\"format\":\"stitchgrid\",\"version\":\"x\"}"))
        assertEquals(BackupError.CORRUPT, failure("{\"format\":\"stitchgrid\",\"version\":0,\"exportedAt\":0,\"patterns\":[]}"))
    }

    @Test
    fun `broken pattern data is corrupt`() {
        val good = BackupFormat.encode(listOf(pattern()), 1)
        assertEquals(BackupError.CORRUPT, failure(good.replace("\"width\":3", "\"width\":0")))
        assertEquals(BackupError.CORRUPT, failure(good.replace("\"width\":3", "\"width\":4")))
        assertEquals(BackupError.CORRUPT, failure(good.replace("\"patterns\":[", "\"patterns\":[7,")))
    }

    @Test
    fun `cells that point at a missing color are corrupt`() {
        val bad = BackupFormat.encode(listOf(Pattern(1, "X", CraftType.OTHER, 1, 1, palette.take(1), shortArrayOf(1), emptyList(), emptyList(), ProgressBits.create(1), 0, 0)), 1)
        // Drop the palette entry so the cell value 1 has no color.
        val withoutColor = bad.replace(Regex("\"palette\":\\[.*?\\}\\]"), "\"palette\":[]")
        assertEquals(BackupError.CORRUPT, failure(withoutColor))
    }

    @Test
    fun `unknown fields and a blank name are tolerated`() {
        val text = BackupFormat.encode(listOf(pattern("   ")), 1).replace("\"patterns\":", "\"future\":true,\"patterns\":")
        val p = (BackupFormat.decode(text) as BackupResult.Success).patterns.single()
        assertEquals("Untitled", p.name)
    }

    @Test
    fun `progress outside stitched cells is dropped`() {
        val p = pattern()
        val bits = p.progress.copyOf().also { ProgressBits.set(it, 4, true) } // cell 4 is empty
        val broken = Pattern(1, p.name, p.craftType, 3, 2, p.palette, p.cells, p.partials, p.backstitches, bits, 1, 2)
        val back = (BackupFormat.decode(BackupFormat.encode(listOf(broken), 1)) as BackupResult.Success).patterns.single()
        assertFalse(ProgressBits.isSet(back.progress, 4))
    }
}
