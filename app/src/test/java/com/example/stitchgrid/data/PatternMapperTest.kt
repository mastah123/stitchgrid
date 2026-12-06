package com.example.stitchgrid.data

import com.example.stitchgrid.domain.Backstitch
import com.example.stitchgrid.domain.CraftType
import com.example.stitchgrid.domain.Pattern
import com.example.stitchgrid.domain.PaletteColor
import com.example.stitchgrid.domain.PartialKind
import com.example.stitchgrid.domain.PartialStitch
import com.example.stitchgrid.domain.ProgressBits
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Test

class PatternMapperTest {

    private fun samplePattern() = Pattern(
        id = 7,
        name = "Round trip",
        craftType = CraftType.CROCHET,
        width = 3,
        height = 2,
        palette = listOf(
            PaletteColor(0xFF112233.toInt(), "A", name = "Navy", brand = "DMC", code = "311"),
            PaletteColor(0xFFFFFFFF.toInt(), "B"),
        ),
        cells = shortArrayOf(1, 2, 0, 0, 2, 1),
        partials = listOf(PartialStitch(2, 0, PartialKind.HALF_SLASH, 1)),
        backstitches = listOf(Backstitch(0, 0, 3, 0, 0, done = true)),
        progress = ProgressBits.create(6).also { ProgressBits.set(it, 1, true) },
        createdAt = 10,
        updatedAt = 20,
    )

    @Test
    fun `a pattern survives conversion to an entity and back`() {
        val original = samplePattern()
        val restored = original.toEntity().toDomain()

        assertEquals(original.id, restored.id)
        assertEquals(original.name, restored.name)
        assertEquals(original.craftType, restored.craftType)
        assertEquals(original.width, restored.width)
        assertEquals(original.height, restored.height)
        assertEquals(original.palette, restored.palette)
        assertArrayEquals(original.cells, restored.cells)
        assertEquals(original.partials, restored.partials)
        assertEquals(original.backstitches, restored.backstitches)
        assertArrayEquals(original.progress, restored.progress)
        assertEquals(original.createdAt, restored.createdAt)
        assertEquals(original.updatedAt, restored.updatedAt)
    }

    @Test
    fun `the entity caches stitch and done counts`() {
        val entity = samplePattern().toEntity()
        // Four cells with a full stitch, plus one more cell that only has a partial stitch.
        assertEquals(5, entity.stitchCount)
        assertEquals(1, entity.doneCount)
    }

    @Test
    fun `an unknown craft name becomes other`() {
        val entity = samplePattern().toEntity().copy(craftType = "WEAVING")
        assertEquals(CraftType.OTHER, entity.toDomain().craftType)
    }
}
