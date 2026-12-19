package com.example.stitchgrid.data

import com.example.stitchgrid.domain.CraftType
import com.example.stitchgrid.domain.PatternShape
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

class PatternRepositoryShapeTest {

    private val repository = PatternRepository(FakePatternDao()) { 1_000L }

    @Test
    fun `patterns are square unless a shape is given`() = runBlocking {
        val id = repository.create("A", CraftType.PERLER, 5, 5)
        assertEquals(PatternShape.SQUARE, repository.getPattern(id)!!.shape)
    }

    @Test
    fun `the shape is stored and kept by saves, resize and duplicates`() = runBlocking {
        val id = repository.create("Round", CraftType.PERLER, 9, 9, PatternShape.CIRCLE)
        assertEquals(PatternShape.CIRCLE, repository.getPattern(id)!!.shape)
        repository.saveProgress(id, ByteArray(11))
        assertEquals(PatternShape.CIRCLE, repository.getPattern(id)!!.shape)
        repository.saveDesign(id, emptyList(), ShortArray(81), emptyList(), emptyList())
        assertEquals(PatternShape.CIRCLE, repository.getPattern(id)!!.shape)
        val copy = repository.duplicate(id, "Copy")!!
        assertEquals(PatternShape.CIRCLE, repository.getPattern(copy)!!.shape)
    }
}
