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

class PatternRepositoryResizeTest {

    private val dao = FakePatternDao()
    private var now = 1_000L
    private val repository = PatternRepository(dao) { now }

    @Test
    fun `resizes and updates cached counts`() {
        runBlocking {
            val id = repository.create("Heart", CraftType.CROSS_STITCH, 4, 4)
            repository.saveDesign(id, listOf(PaletteColor(0xFFFF0000.toInt(), "A")), ShortArray(16) { 1 }, emptyList(), emptyList())
            now = 2_000L

            assertTrue(repository.resize(id, 2, 3, Anchor.START, Anchor.START))

            val p = repository.getPattern(id)!!
            assertEquals(2, p.width)
            assertEquals(3, p.height)
            assertEquals(6, p.cells.size)
            assertEquals(2_000L, p.updatedAt)
            val summary = repository.observeSummary(id).first()!!
            assertEquals(6, summary.stitchCount)
        }
    }

    @Test
    fun `missing pattern returns false and bad size throws`() {
        runBlocking {
            assertFalse(repository.resize(99, 5, 5, Anchor.START, Anchor.START))
            val id = repository.create("A", CraftType.OTHER, 4, 4)
            val failed = runCatching { repository.resize(id, 251, 5, Anchor.START, Anchor.START) }
            assertTrue(failed.exceptionOrNull() is IllegalArgumentException)
        }
    }
}
