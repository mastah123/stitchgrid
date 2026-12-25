package com.example.stitchgrid.domain.export

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ExportOptionsTest {
    @Test
    fun `options survive encode and decode`() {
        val o = ExportOptions(ExportFormat.PDF, ExportSize.S, false, 5, false, false, true, true)
        assertEquals(o, ExportOptions.decode(o.encode()))
        assertEquals(ExportOptions(), ExportOptions.decode(ExportOptions().encode()))
    }

    @Test
    fun `bad text gives null`() {
        assertNull(ExportOptions.decode(""))
        assertNull(ExportOptions.decode("PNG|L|true|10|true|true|true"))
        assertNull(ExportOptions.decode("GIF|L|true|10|true|true|true|true"))
        assertNull(ExportOptions.decode("PNG|XL|true|10|true|true|true|true"))
        assertNull(ExportOptions.decode("PNG|L|true|7|true|true|true|true"))
        assertNull(ExportOptions.decode("PNG|L|yes|10|true|true|true|true"))
    }

    @Test
    fun `preset names are cleaned`() {
        assertEquals("Print", ExportPresets.cleanName("  Print \n"))
        assertNull(ExportPresets.cleanName("   "))
        assertEquals(24, ExportPresets.cleanName("x".repeat(40))!!.length)
    }

    @Test
    fun `presets round trip and skip broken lines`() {
        val list = listOf(
            ExportPreset("Web", ExportOptions(size = ExportSize.M)),
            ExportPreset("Print", ExportOptions(format = ExportFormat.PDF, watermark = true)),
        )
        assertEquals(list, ExportPresets.decode(ExportPresets.encode(list)))
        assertEquals(list, ExportPresets.decode(ExportPresets.encode(list) + "\nbroken line"))
        assertEquals(emptyList<ExportPreset>(), ExportPresets.decode(null))
    }

    @Test
    fun `adding a preset with the same name replaces it and the list has a limit`() {
        val a = ExportPreset("A", ExportOptions())
        val replaced = ExportPresets.with(listOf(a), ExportPreset("a", ExportOptions(showGrid = false)))!!
        assertEquals(1, replaced.size)
        assertEquals(false, replaced[0].options.showGrid)
        val full = (1..ExportPresets.MAX_PRESETS).map { ExportPreset("P$it", ExportOptions()) }
        assertNull(ExportPresets.with(full, ExportPreset("New", ExportOptions())))
    }

    @Test
    fun `shape is kept and old presets without a shape get the box`() {
        val cross = ExportOptions(shape = ExportShape.CROSS)
        assertEquals(cross, ExportOptions.decode(cross.encode()))
        assertEquals(ExportOptions(), ExportOptions.decode("PNG|L|true|10|true|true|false|false"))
        assertNull(ExportOptions.decode("PNG|L|true|10|true|true|false|false|STAR"))
    }

    @Test
    fun `layout is kept and older presets use pixels`() {
        val knots = ExportOptions(layout = ExportLayout.KNOTS)
        assertEquals(knots, ExportOptions.decode(knots.encode()))
        assertEquals(ExportLayout.PIXELS, ExportOptions.decode("PNG|L|true|10|true|true|false|false|BOX")!!.layout)
        assertNull(ExportOptions.decode("PNG|L|true|10|true|true|false|false|BOX|WEAVE"))
    }

    @Test
    fun `knot type is kept and older presets use alpha`() {
        val normal = ExportOptions(layout = ExportLayout.KNOTS, knotStyle = KnotStyle.NORMAL)
        assertEquals(normal, ExportOptions.decode(normal.encode()))
        assertEquals(KnotStyle.ALPHA, ExportOptions.decode("PNG|L|true|10|true|true|false|false|BOX|KNOTS")!!.knotStyle)
        assertNull(ExportOptions.decode("PNG|L|true|10|true|true|false|false|BOX|KNOTS|SPIRAL"))
    }
}
