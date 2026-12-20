package com.example.stitchgrid.data

import com.example.stitchgrid.domain.CraftType
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PatternRepositoryFavoriteTest {

    private val repository = PatternRepository(FakePatternDao()) { 1_000L }

    @Test
    fun `a pattern can be marked and unmarked`() = runBlocking {
        val id = repository.create("A", CraftType.OTHER, 3, 3)
        assertFalse(repository.getPattern(id)!!.favorite)
        assertTrue(repository.setFavorite(id, true))
        assertTrue(repository.getPattern(id)!!.favorite)
        assertTrue(repository.observeSummaries().first().single().favorite)
        assertTrue(repository.setFavorite(id, false))
        assertFalse(repository.getPattern(id)!!.favorite)
    }

    @Test
    fun `marking a missing pattern reports false`() = runBlocking {
        assertFalse(repository.setFavorite(99, true))
    }

    @Test
    fun `saving and ticking keep the favorite`() = runBlocking {
        val id = repository.create("A", CraftType.OTHER, 3, 3)
        repository.setFavorite(id, true)
        val bits = com.example.stitchgrid.domain.ProgressBits.create(9)
        repository.saveProgress(id, bits)
        assertTrue(repository.getPattern(id)!!.favorite)
    }

    @Test
    fun `a copy is not a favorite`() = runBlocking {
        val id = repository.create("A", CraftType.OTHER, 3, 3)
        repository.setFavorite(id, true)
        val copy = repository.duplicate(id, "B")!!
        assertFalse(repository.getPattern(copy)!!.favorite)
        assertEquals(true, repository.getPattern(id)!!.favorite)
    }
}
