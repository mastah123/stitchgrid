package com.example.stitchgrid.data

import com.example.stitchgrid.domain.CraftType
import com.example.stitchgrid.domain.PaletteColor
import com.example.stitchgrid.domain.Pattern
import com.example.stitchgrid.domain.ProgressBits
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PatternRepositorySaveDesignTest {

    private val dao = FakePatternDao()
    private var now = 1_000L
    private val repository = PatternRepository(dao) { now }
    private val red = PaletteColor(0xFFFF0000.toInt(), "A")

    @Test
    fun `saves the design and updates the cached stitch count`() {
        runBlocking {
            val id = repository.create("Heart", CraftType.CROSS_STITCH, 4, 4)
            now = 2_000L
            val cells = ShortArray(16).also {
                it[0] = 1
                it[1] = 1
                it[2] = 1
            }

            assertTrue(repository.saveDesign(id, listOf(red), cells, emptyList(), emptyList()))

            val pattern = repository.getPattern(id)
            assertNotNull(pattern)
            assertEquals(listOf(red), pattern!!.palette)
            assertArrayEquals(cells, pattern.cells)
            assertEquals(2_000L, pattern.updatedAt)
            assertEquals(1_000L, pattern.createdAt)
            assertEquals(3, repository.observeSummary(id).first()!!.stitchCount)
        }
    }

    @Test
    fun `keeps progress only on cells that still have a stitch`() {
        runBlocking {
            val progress = ProgressBits.create(16).also {
                ProgressBits.set(it, 0, true)
                ProgressBits.set(it, 5, true)
            }
            val original = Pattern(
                id = 0,
                name = "Progress",
                craftType = CraftType.OTHER,
                width = 4,
                height = 4,
                palette = listOf(red),
                cells = ShortArray(16).also {
                    it[0] = 1
                    it[5] = 1
                },
                partials = emptyList(),
                backstitches = emptyList(),
                progress = progress,
                createdAt = 1,
                updatedAt = 1,
            )
            val id = dao.insert(original.toEntity())

            val cells = ShortArray(16).also { it[0] = 1 }
            assertTrue(repository.saveDesign(id, listOf(red), cells, emptyList(), emptyList()))

            val summary = repository.observeSummary(id).first()!!
            assertEquals(1, summary.stitchCount)
            assertEquals(1, summary.doneCount)
        }
    }

    @Test
    fun `returns false for a pattern that no longer exists`() {
        runBlocking {
            assertFalse(repository.saveDesign(999, emptyList(), ShortArray(16), emptyList(), emptyList()))
        }
    }

    @Test(expected = IllegalArgumentException::class)
    fun `rejects cell data that does not match the grid`() {
        runBlocking {
            val id = repository.create("Wrong size", CraftType.OTHER, 4, 4)
            repository.saveDesign(id, emptyList(), ShortArray(3), emptyList(), emptyList())
        }
    }
}
