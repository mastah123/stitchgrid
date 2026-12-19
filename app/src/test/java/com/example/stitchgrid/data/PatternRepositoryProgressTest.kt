package com.example.stitchgrid.data

import com.example.stitchgrid.domain.CraftType
import com.example.stitchgrid.domain.PaletteColor
import com.example.stitchgrid.domain.ProgressBits
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PatternRepositoryProgressTest {

    private val dao = FakePatternDao()
    private var now = 1_000L
    private val deleted = mutableListOf<Long>()
    private val repository = PatternRepository(dao, onDeleted = { deleted += it }) { now }
    private val red = PaletteColor(0xFFFF0000.toInt(), "A")

    @Test
    fun `saves progress and the cached done count`() {
        runBlocking {
            val id = repository.create("Heart", CraftType.CROSS_STITCH, 4, 4)
            repository.saveDesign(id, listOf(red), ShortArray(16) { 1 }, emptyList(), emptyList())
            now = 3_000L
            val bits = ProgressBits.create(16).also {
                ProgressBits.set(it, 0, true)
                ProgressBits.set(it, 3, true)
            }

            assertTrue(repository.saveProgress(id, bits))

            val pattern = repository.getPattern(id)!!
            assertEquals(2, pattern.doneCount)
            assertEquals(3_000L, pattern.updatedAt)
        }
    }

    @Test
    fun `saving progress for a missing pattern returns false`() {
        runBlocking { assertFalse(repository.saveProgress(99, ProgressBits.create(4))) }
    }

    @Test
    fun `delete calls the onDeleted hook`() {
        runBlocking {
            val id = repository.create("Heart", CraftType.CROSS_STITCH, 4, 4)
            repository.delete(id)
            assertEquals(listOf(id), deleted)
        }
    }
}
