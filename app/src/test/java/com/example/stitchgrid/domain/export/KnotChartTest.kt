package com.example.stitchgrid.domain.export

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import java.util.Random

class KnotChartTest {

    private val a = 0xFF112233.toInt()
    private val b = 0xFFAABBCC.toInt()
    private val c = 0xFF445566.toInt()

    private fun argbOf(value: Short): Int = when (value.toInt()) {
        1 -> a
        2 -> b
        else -> c
    }

    private fun ok(result: KnotResult): KnotChart =
        (result as? KnotResult.Ok)?.chart ?: run { fail("expected a chart, got $result"); throw IllegalStateException() }

    /** Walks the chart row by row and checks every knot shows the color it says it shows. */
    private fun assertConsistent(chart: KnotChart) {
        val slots = IntArray(chart.strings) { it }
        for (k in chart.knots) {
            val left = slots[k.slot]
            val right = slots[k.slot + 1]
            val shown = if (k.forward) chart.stringColors[left] else chart.stringColors[right]
            assertEquals(k.argb, shown)
            slots[k.slot] = right
            slots[k.slot + 1] = left
        }
    }

    @Test
    fun `one color gives only forward knots and the right counts`() {
        val chart = ok(KnotChartBuilder.build(ShortArray(6) { 1 }, 2, 3, ::argbOf))
        assertEquals(4, chart.strings)
        assertEquals(3, chart.rows)
        // Rows 0 and 2 have two knots, row 1 has one.
        assertEquals(5, chart.knots.size)
        assertTrue(chart.knots.all { it.forward && it.argb == a })
        assertConsistent(chart)
    }

    @Test
    fun `odd rows start one string in`() {
        val chart = ok(KnotChartBuilder.build(ShortArray(9) { 1 }, 3, 3, ::argbOf))
        assertEquals(listOf(0, 2, 4), chart.knots.filter { it.row == 0 }.map { it.slot })
        assertEquals(listOf(1, 3), chart.knots.filter { it.row == 1 }.map { it.slot })
    }

    @Test
    fun `an empty pattern has no chart`() {
        val result = KnotChartBuilder.build(ShortArray(9), 3, 3, ::argbOf)
        assertEquals(KnotProblem.Empty, (result as KnotResult.Failed).problem)
    }

    @Test
    fun `three colors and big patterns are refused`() {
        val three = KnotChartBuilder.build(shortArrayOf(1, 2, 3, 1), 2, 2, ::argbOf)
        assertEquals(KnotProblem.TooManyColors(3), (three as KnotResult.Failed).problem)
        val wide = KnotChartBuilder.build(ShortArray(21) { 1 }, 21, 1, ::argbOf)
        assertEquals(KnotProblem.TooBig, (wide as KnotResult.Failed).problem)
    }

    @Test
    fun `a drawing made by real knotting can always be rebuilt`() {
        val random = Random(7)
        repeat(60) {
            val width = 2 + random.nextInt(5)
            val height = 2 + random.nextInt(10)
            val strings = 2 * width
            val color = IntArray(strings) { random.nextInt(2) }
            val slots = IntArray(strings) { it }
            val cells = ShortArray(width * height) { 1 }
            for (y in 0 until height) {
                val count = if (y % 2 == 0) width else width - 1
                for (k in 0 until count) {
                    val p = 2 * k + y % 2
                    val forward = random.nextBoolean()
                    val shown = if (forward) color[slots[p]] else color[slots[p + 1]]
                    cells[y * width + k] = (shown + 1).toShort()
                    slots[p] = slots[p + 1].also { slots[p + 1] = slots[p] }
                }
            }
            assertConsistent(ok(KnotChartBuilder.build(cells, width, height, ::argbOf)))
        }
    }

    @Test
    fun `any two color drawing gives a consistent chart or is refused`() {
        val random = Random(11)
        repeat(60) {
            val width = 2 + random.nextInt(5)
            val height = 2 + random.nextInt(8)
            val cells = ShortArray(width * height) { (1 + random.nextInt(2)).toShort() }
            when (val result = KnotChartBuilder.build(cells, width, height, ::argbOf)) {
                is KnotResult.Ok -> assertConsistent(result.chart)
                is KnotResult.Failed -> assertEquals(KnotProblem.CannotBeKnotted, result.problem)
            }
        }
    }
}
