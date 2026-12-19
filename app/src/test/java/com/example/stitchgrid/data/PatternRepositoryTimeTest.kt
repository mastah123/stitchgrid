package com.example.stitchgrid.data

import com.example.stitchgrid.domain.CraftType
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PatternRepositoryTimeTest {

    private var now = 1_000L
    private val repository = PatternRepository(FakePatternDao()) { now }

    @Test
    fun `tracked time starts at zero and adds up`() = runBlocking {
        val id = repository.create("A", CraftType.OTHER, 3, 3)
        assertEquals(0L, repository.getPattern(id)!!.trackedMillis)
        assertTrue(repository.addTrackedTime(id, 60_000))
        assertTrue(repository.addTrackedTime(id, 5_000))
        assertEquals(65_000L, repository.getPattern(id)!!.trackedMillis)
        assertEquals(65_000L, repository.observeSummaries().first().single().trackedMillis)
    }

    @Test
    fun `adding time does not change the last changed date`() = runBlocking {
        val id = repository.create("A", CraftType.OTHER, 3, 3)
        now = 9_000L
        repository.addTrackedTime(id, 1_000)
        assertEquals(1_000L, repository.getPattern(id)!!.updatedAt)
    }

    @Test
    fun `nothing to add or a missing pattern reports false`() = runBlocking {
        val id = repository.create("A", CraftType.OTHER, 3, 3)
        assertFalse(repository.addTrackedTime(id, 0))
        assertFalse(repository.addTrackedTime(id, -5))
        assertFalse(repository.addTrackedTime(99, 1_000))
    }

    @Test
    fun `saving progress and design keep the tracked time`() = runBlocking {
        val id = repository.create("A", CraftType.OTHER, 3, 3)
        repository.addTrackedTime(id, 42_000)
        repository.saveProgress(id, ByteArray(2))
        assertEquals(42_000L, repository.getPattern(id)!!.trackedMillis)
        repository.saveDesign(id, emptyList(), ShortArray(9), emptyList(), emptyList())
        assertEquals(42_000L, repository.getPattern(id)!!.trackedMillis)
    }

    @Test
    fun `a duplicate starts with no tracked time`() = runBlocking {
        val id = repository.create("A", CraftType.OTHER, 3, 3)
        repository.addTrackedTime(id, 42_000)
        val copy = repository.duplicate(id, "B")!!
        assertEquals(0L, repository.getPattern(copy)!!.trackedMillis)
        assertEquals(42_000L, repository.getPattern(id)!!.trackedMillis)
    }
}
