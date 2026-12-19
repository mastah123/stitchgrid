package com.example.stitchgrid.domain.export

import org.junit.Assert.assertEquals
import org.junit.Test

class ChartLayoutTest {

    @Test
    fun `tiles cover the grid exactly once`() {
        val tiles = ChartLayout.tiles(25, 12, 10, 5)
        assertEquals(9, tiles.size)
        assertEquals(25 * 12, tiles.sumOf { it.columns * it.rows })
        assertEquals(ChartLayout.Tile(20, 10, 25, 12), tiles.last())
    }

    @Test
    fun `a small grid is one tile`() {
        assertEquals(listOf(ChartLayout.Tile(0, 0, 4, 3)), ChartLayout.tiles(4, 3, 35, 51))
    }

    @Test
    fun `tiles run left to right then top to bottom`() {
        val tiles = ChartLayout.tiles(4, 4, 2, 2)
        assertEquals(listOf(0 to 0, 2 to 0, 0 to 2, 2 to 2), tiles.map { it.x0 to it.y0 })
    }

    @Test(expected = IllegalArgumentException::class)
    fun `a page must hold a cell`() {
        ChartLayout.tiles(4, 4, 0, 2)
    }

    @Test
    fun `png cell size shrinks for big grids and stays in range`() {
        assertEquals(32, ChartLayout.pngCellSize(10, 10))
        assertEquals(12, ChartLayout.pngCellSize(250, 250))
        assertEquals(4, ChartLayout.pngCellSize(250, 250, maxSide = 100))
    }

    @Test
    fun `fit holds at least one`() {
        assertEquals(1, ChartLayout.fit(5f, 20f))
        assertEquals(3, ChartLayout.fit(65f, 20f))
    }
}
