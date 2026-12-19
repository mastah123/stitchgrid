package com.example.stitchgrid.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SymbolPoolTest {

    @Test
    fun `symbols are all different`() {
        assertEquals(SymbolPool.symbols.size, SymbolPool.symbols.toSet().size)
        assertEquals(SymbolPool.symbols.size, SymbolPool.MAX_COLORS)
    }

    @Test
    fun `next free skips symbols that are taken`() {
        val first = SymbolPool.symbols[0]
        val second = SymbolPool.symbols[1]
        val third = SymbolPool.symbols[2]
        assertEquals(first, SymbolPool.nextFree(emptyList()))
        assertEquals(third, SymbolPool.nextFree(listOf(first, second)))
    }

    @Test
    fun `next free is null when every symbol is taken`() {
        assertNull(SymbolPool.nextFree(SymbolPool.symbols))
    }
}
