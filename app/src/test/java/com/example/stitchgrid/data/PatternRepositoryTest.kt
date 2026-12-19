package com.example.stitchgrid.data

import com.example.stitchgrid.domain.CraftType
import com.example.stitchgrid.domain.Pattern
import com.example.stitchgrid.domain.PaletteColor
import com.example.stitchgrid.domain.ProgressBits
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PatternRepositoryTest {

    private val dao = FakePatternDao()
    private var now = 1_000L
    private val repository = PatternRepository(dao) { now }

    @Test
    fun `create stores an empty pattern with a trimmed name`() {
        runBlocking {
            val id = repository.create("  Heart  ", CraftType.CROSS_STITCH, 20, 10)

            val summary = repository.observeSummary(id).first()
            assertNotNull(summary)
            assertEquals("Heart", summary!!.name)
            assertEquals(CraftType.CROSS_STITCH, summary.craftType)
            assertEquals(20, summary.width)
            assertEquals(10, summary.height)
            assertEquals(0, summary.stitchCount)
            assertEquals(0, summary.doneCount)
            assertEquals(1_000L, summary.createdAt)
        }
    }

    @Test(expected = IllegalArgumentException::class)
    fun `create rejects a blank name`() {
        runBlocking { repository.create("   ", CraftType.OTHER, 10, 10) }
    }

    @Test(expected = IllegalArgumentException::class)
    fun `create rejects an oversized grid`() {
        runBlocking { repository.create("Big", CraftType.OTHER, 251, 10) }
    }

    @Test
    fun `getPattern returns the full pattern`() {
        runBlocking {
            val id = repository.create("Full", CraftType.BEADING, 20, 10)

            val pattern = repository.getPattern(id)
            assertNotNull(pattern)
            assertEquals(200, pattern!!.cells.size)
            assertEquals(ProgressBits.create(200).size, pattern.progress.size)
            assertTrue(pattern.palette.isEmpty())
        }
    }

    @Test
    fun `summaries list the newest change first`() {
        runBlocking {
            now = 1_000L
            repository.create("Older", CraftType.OTHER, 5, 5)
            now = 2_000L
            repository.create("Newer", CraftType.OTHER, 5, 5)

            val names = repository.observeSummaries().first().map { it.name }
            assertEquals(listOf("Newer", "Older"), names)
        }
    }

    @Test
    fun `rename trims the name and updates the change time`() {
        runBlocking {
            val id = repository.create("Old", CraftType.OTHER, 5, 5)
            now = 2_000L

            assertTrue(repository.rename(id, "  New name "))

            val summary = repository.observeSummary(id).first()!!
            assertEquals("New name", summary.name)
            assertEquals(2_000L, summary.updatedAt)
            assertEquals(1_000L, summary.createdAt)
        }
    }

    @Test
    fun `rename refuses a blank name`() {
        runBlocking {
            val id = repository.create("Keep", CraftType.OTHER, 5, 5)

            assertFalse(repository.rename(id, "   "))
            assertEquals("Keep", repository.observeSummary(id).first()!!.name)
        }
    }

    @Test
    fun `rename reports false for a missing pattern`() {
        runBlocking { assertFalse(repository.rename(999, "Nope")) }
    }

    @Test
    fun `duplicate copies the design and starts progress again`() {
        runBlocking {
            val source = Pattern(
                id = 0,
                name = "Src",
                craftType = CraftType.BEADING,
                width = 4,
                height = 2,
                palette = listOf(PaletteColor(0xFF112233.toInt(), "A")),
                cells = shortArrayOf(1, 1, 0, 0, 1, 0, 0, 1),
                partials = emptyList(),
                backstitches = emptyList(),
                progress = ProgressBits.create(8).also {
                    ProgressBits.set(it, 0, true)
                    ProgressBits.set(it, 1, true)
                },
                createdAt = 1,
                updatedAt = 1,
            )
            val sourceId = dao.insert(source.toEntity())
            now = 5_000L

            val copyId = repository.duplicate(sourceId, "Src (copy)")
            assertNotNull(copyId)
            assertNotEquals(sourceId, copyId)

            val copy = repository.getPattern(copyId!!)!!
            assertEquals("Src (copy)", copy.name)
            assertEquals(CraftType.BEADING, copy.craftType)
            assertEquals(source.palette, copy.palette)
            assertArrayEquals(source.cells, copy.cells)
            assertEquals(0, copy.doneCount)
            assertEquals(5_000L, copy.createdAt)

            // The original keeps its progress.
            assertEquals(2, repository.getPattern(sourceId)!!.doneCount)
        }
    }

    @Test
    fun `duplicate with a blank name keeps the original name`() {
        runBlocking {
            val id = repository.create("Original", CraftType.OTHER, 5, 5)

            val copyId = repository.duplicate(id, "   ")!!

            assertEquals("Original", repository.getPattern(copyId)!!.name)
        }
    }

    @Test
    fun `duplicate returns null for a missing pattern`() {
        runBlocking { assertNull(repository.duplicate(999, "Copy")) }
    }

    @Test
    fun `delete removes the pattern`() {
        runBlocking {
            val id = repository.create("Gone", CraftType.OTHER, 5, 5)

            repository.delete(id)

            assertNull(repository.getPattern(id))
            assertTrue(repository.observeSummaries().first().isEmpty())
        }
    }
}
