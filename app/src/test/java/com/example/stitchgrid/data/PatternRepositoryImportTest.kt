package com.example.stitchgrid.data

import com.example.stitchgrid.domain.CraftType
import com.example.stitchgrid.domain.PaletteColor
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PatternRepositoryImportTest {

    private val dao = FakePatternDao()
    private val repository = PatternRepository(dao) { 5_000L }
    private val palette = listOf(PaletteColor(0xFFFF0000.toInt(), "A", "Red", "DMC", "666"))

    @Test
    fun `creates a pattern from an imported design`() {
        runBlocking {
            val cells = shortArrayOf(1, 0, 0, 1, 1, 0)
            val id = repository.createFromImport("Fox", CraftType.CROSS_STITCH, 3, 2, palette, cells)

            val p = repository.getPattern(id)!!
            assertEquals("Fox", p.name)
            assertEquals(3, p.width)
            assertEquals(2, p.height)
            assertEquals(palette, p.palette)
            assertArrayEquals(cells, p.cells)
            assertEquals(5_000L, p.createdAt)
            assertEquals(0, p.doneCount)
            assertEquals(3, repository.observeSummary(id).first()!!.stitchCount)
        }
    }

    @Test
    fun `a blank name is rejected`() {
        val failed = runCatching {
            runBlocking { repository.createFromImport("  ", CraftType.OTHER, 1, 1, palette, shortArrayOf(1)) }
        }
        assertTrue(failed.exceptionOrNull() is IllegalArgumentException)
    }

    @Test
    fun `cells that do not match the size are rejected`() {
        val failed = runCatching {
            runBlocking { repository.createFromImport("X", CraftType.OTHER, 2, 2, palette, shortArrayOf(1)) }
        }
        assertTrue(failed.exceptionOrNull() is IllegalArgumentException)
    }
}
