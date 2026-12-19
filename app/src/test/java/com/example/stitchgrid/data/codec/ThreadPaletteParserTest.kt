package com.example.stitchgrid.data.codec

import com.example.stitchgrid.domain.ThreadColor
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Test

class ThreadPaletteParserTest {

    @Test
    fun `parses colors and skips entries with an invalid hex value`() {
        val text = """
            {"brand":"DMC","colors":[
              {"code":"310","name":"Black","hex":"000000"},
              {"code":"321","name":"Red","hex":"C72B3B"},
              {"code":"X","name":"Broken","hex":"ZZZ"}
            ]}
        """.trimIndent()

        val colors = ThreadPaletteParser.parse(text)

        assertEquals(2, colors.size)
        assertEquals(ThreadColor("DMC", "310", "Black", 0xFF000000.toInt()), colors[0])
        assertEquals(0xFFC72B3B.toInt(), colors[1].argb)
    }

    @Test
    fun `ignores unknown keys`() {
        val text = """{"brand":"DMC","version":2,"colors":[{"code":"1","name":"A","hex":"FFFFFF","extra":true}]}"""
        assertEquals(1, ThreadPaletteParser.parse(text).size)
    }

    @Test
    fun `the bundled DMC file parses with unique codes and opaque colors`() {
        val file = listOf(
            File("src/main/assets/threads/dmc.json"),
            File("app/src/main/assets/threads/dmc.json"),
        ).firstOrNull { it.exists() }
        assumeTrue("dmc.json not found from the test working directory", file != null)

        val colors = ThreadPaletteParser.parse(file!!.readText())

        assertTrue(colors.size >= 40)
        assertEquals(colors.size, colors.map { it.code }.toSet().size)
        assertTrue(colors.all { (it.argb ushr 24) == 0xFF })
        assertTrue(colors.all { it.brand == "DMC" })
    }
}
