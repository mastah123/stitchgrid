package com.example.stitchgrid.data.codec

import org.junit.Assert.assertArrayEquals
import org.junit.Test

class CellCodecTest {

    @Test
    fun `round trips empty small and large values`() {
        val cells = shortArrayOf(0, 1, 2, 255, 256, 1000, 32767)
        val decoded = CellCodec.decode(CellCodec.encode(cells), cells.size)
        assertArrayEquals(cells, decoded)
    }

    @Test
    fun `stores two bytes per cell with the low byte first`() {
        val bytes = CellCodec.encode(shortArrayOf(0x0102))
        assertArrayEquals(byteArrayOf(0x02, 0x01), bytes)
    }

    @Test
    fun `round trips a full 250 by 250 grid`() {
        val cells = ShortArray(250 * 250) { (it % 300).toShort() }
        val decoded = CellCodec.decode(CellCodec.encode(cells), cells.size)
        assertArrayEquals(cells, decoded)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `rejects data of the wrong size`() {
        CellCodec.decode(ByteArray(3), 2)
    }
}
