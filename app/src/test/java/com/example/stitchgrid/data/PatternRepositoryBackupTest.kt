package com.example.stitchgrid.data

import com.example.stitchgrid.domain.CraftType
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PatternRepositoryBackupTest {

    private val dao = FakePatternDao()
    private val repository = PatternRepository(dao) { 1_000L }

    @Test
    fun `all patterns are returned oldest first`() {
        runBlocking {
            repository.create("A", CraftType.OTHER, 2, 2)
            repository.create("B", CraftType.OTHER, 3, 3)
            assertEquals(listOf("A", "B"), repository.getAllPatterns().map { it.name })
        }
    }

    @Test
    fun `imported patterns are added as new ones`() {
        runBlocking {
            repository.create("A", CraftType.OTHER, 2, 2)
            val copies = repository.getAllPatterns()

            assertEquals(1, repository.importPatterns(copies))

            val all = repository.getAllPatterns()
            assertEquals(2, all.size)
            assertEquals(2, all.map { it.id }.toSet().size)
            assertTrue(all.all { it.name == "A" })
        }
    }
}
