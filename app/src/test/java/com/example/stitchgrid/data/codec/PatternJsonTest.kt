package com.example.stitchgrid.data.codec

import com.example.stitchgrid.domain.Backstitch
import com.example.stitchgrid.domain.PaletteColor
import com.example.stitchgrid.domain.PartialKind
import com.example.stitchgrid.domain.PartialStitch
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PatternJsonTest {

    @Test
    fun `palette round trips with and without thread details`() {
        val palette = listOf(
            PaletteColor(0xFF112233.toInt(), "A", name = "Navy", brand = "DMC", code = "311"),
            PaletteColor(0xFFFFFFFF.toInt(), "B"),
        )
        assertEquals(palette, PatternJson.decodePalette(PatternJson.encodePalette(palette)))
    }

    @Test
    fun `partial stitches round trip`() {
        val partials = listOf(
            PartialStitch(0, 0, PartialKind.HALF_SLASH, 0),
            PartialStitch(4, 2, PartialKind.QUARTER_BOTTOM_RIGHT, 3),
        )
        assertEquals(partials, PatternJson.decodePartials(PatternJson.encodePartials(partials)))
    }

    @Test
    fun `backstitches round trip including the done flag`() {
        val lines = listOf(
            Backstitch(0, 0, 3, 0, 1),
            Backstitch(2, 2, 2, 5, 0, done = true),
        )
        assertEquals(lines, PatternJson.decodeBackstitches(PatternJson.encodeBackstitches(lines)))
    }

    @Test
    fun `empty lists encode and decode`() {
        assertEquals("[]", PatternJson.encodePalette(emptyList()))
        assertTrue(PatternJson.decodePartials("[]").isEmpty())
        assertTrue(PatternJson.decodeBackstitches("[]").isEmpty())
    }

    @Test
    fun `unknown keys from newer versions are ignored`() {
        val decoded = PatternJson.decodePalette("""[{"argb":1,"symbol":"A","futureField":"x"}]""")
        assertEquals(listOf(PaletteColor(1, "A")), decoded)
    }
}
