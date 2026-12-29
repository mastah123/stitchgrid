package com.example.stitchgrid.domain.export

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ThreadKnotChartTest {
    private val colors = intArrayOf(0xFFFFFFFF.toInt(), 0xFFFF0000.toInt(), 0xFF00FF00.toInt())
    private fun chart(width: Int, vararg rows: String): ThreadKnotChart {
        val cells = ShortArray(width * rows.size) { (rows[it / width][it % width] - '0').toShort() }
        return ThreadKnots.build(cells, width, rows.size) { colors[it.toInt()] }!!
    }

    @Test
    fun `rows alternate between left to right and right to left`() {
        val c = chart(3, "010", "000", "000")
        assertTrue(c.rightwards(0))
        assertFalse(c.rightwards(1))
        assertTrue(c.rightwards(2))
    }

    @Test
    fun `an empty drawing has no chart`() {
        assertNull(ThreadKnots.build(ShortArray(4), 2, 2) { colors[it.toInt()] })
    }

    @Test
    fun `a new color comes in on the side the row starts and leaves in its direction`() {
        // Row 1 goes right, row 2 goes left: red appears in row 2 only.
        val c = chart(4, "0000", "0010", "0000")
        val red = c.colors.indexOf(colors[1])
        val enter = c.labels.first { it.thread == red && it.enters }
        val leave = c.labels.first { it.thread == red && !it.enters }
        assertEquals(1, enter.row)
        assertTrue(enter.atRight)
        assertEquals(1, leave.row)
        assertFalse(leave.atRight)
        // The first thread enters at the left of row 1 and leaves at the right of the last row.
        assertFalse(c.labels.first { it.thread == 0 && it.enters }.atRight)
        assertTrue(c.labels.first { it.thread == 0 && !it.enters }.atRight)
    }

    @Test
    fun `a run starts where the row is entered and a thread links its runs in different rows`() {
        val c = chart(4, "0110", "0110")
        val red = c.colors.indexOf(colors[1])
        val first = c.runs.first { it.thread == red && it.row == 0 }
        val second = c.runs.first { it.thread == red && it.row == 1 }
        assertEquals(1, first.from)
        assertEquals(2, first.to)
        assertEquals(2, second.from)
        assertEquals(1, second.to)
        val link = c.links.single { it.thread == red }
        assertEquals(0, link.fromRow)
        assertEquals(2, link.fromColumn)
        assertEquals(1, link.toRow)
        assertEquals(2, link.toColumn)
    }

    @Test
    fun `one thread does all runs of a color and letters follow the order of entry`() {
        val c = chart(5, "00000", "00200", "10001")
        assertEquals(3, c.colors.size)
        assertEquals("A", c.letter(c.colors.indexOf(colors[0])))
        assertEquals("B", c.letter(c.colors.indexOf(colors[2])))
        assertEquals("C", c.letter(c.colors.indexOf(colors[1])))
        // Red has two runs in the last row (left to right): no link between them, they are in the same row.
        assertTrue(c.links.none { it.thread == c.colors.indexOf(colors[1]) })
    }

    @Test
    fun `a row lists its threads in tying order with the knots of each`() {
        // Row 2 goes left: white, then red twice... red [3,4] -> from the right: red x2, white x3.
        val c = chart(5, "00000", "00000", "00011")
        val first = c.rowSteps(0)
        assertTrue(first.rightwards)
        assertEquals(listOf("A" to 5), first.steps)
        val last = c.rowSteps(2)
        assertTrue(last.rightwards)
        assertEquals(listOf("A" to 3, "B" to 2), last.steps)
        assertEquals(listOf("B"), last.enters)
        assertEquals(listOf("A", "B"), last.leaves)
        val middle = c.rowSteps(1)
        assertFalse(middle.rightwards)
        assertTrue(middle.enters.isEmpty())
    }
}
