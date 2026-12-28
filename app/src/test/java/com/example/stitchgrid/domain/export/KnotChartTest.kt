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
            val shown = if (k.kind.showsLeft) chart.stringColors[left] else chart.stringColors[right]
            assertEquals(k.argb, shown)
            if (k.kind.swaps) {
                slots[k.slot] = right
                slots[k.slot + 1] = left
            }
        }
    }

    @Test
    fun `one color gives only forward knots and the right counts`() {
        val chart = ok(KnotChartBuilder.build(ShortArray(6) { 1 }, 2, 3, KnotStyle.ALPHA, ::argbOf))
        assertEquals(4, chart.strings)
        assertEquals(3, chart.rows)
        // Rows 0 and 2 have two knots, row 1 has one.
        assertEquals(5, chart.knots.size)
        assertTrue(chart.knots.all { it.kind == KnotKind.F && it.argb == a })
        assertConsistent(chart)
    }

    @Test
    fun `odd rows start one string in`() {
        val chart = ok(KnotChartBuilder.build(ShortArray(9) { 1 }, 3, 3, KnotStyle.ALPHA, ::argbOf))
        assertEquals(listOf(0, 2, 4), chart.knots.filter { it.row == 0 }.map { it.slot })
        assertEquals(listOf(1, 3), chart.knots.filter { it.row == 1 }.map { it.slot })
    }

    @Test
    fun `an empty pattern has no chart`() {
        val result = KnotChartBuilder.build(ShortArray(9), 3, 3, KnotStyle.ALPHA, ::argbOf)
        assertEquals(KnotProblem.Empty, (result as KnotResult.Failed).problem)
    }

    @Test
    fun `a string can start with a color the drawing does not use`() {
        val cells = ShortArray(2 * 4) { 1 }
        for (style in KnotStyle.entries) {
            val chart = ok(KnotChartBuilder.build(cells, 2, 4, style, mapOf(0 to c), ::argbOf))
            assertEquals(c, chart.stringColors[0])
            assertConsistent(chart)
        }
    }

    @Test
    fun `knots show the colors of their strings as the chart says`() {
        val cells = ShortArray(2 * 4) { if (it % 3 == 0) 2 else 1 }
        val chart = ok(KnotChartBuilder.build(cells, 2, 4, KnotStyle.ALPHA, ::argbOf))
        val shown = chart.shownWith(chart.stringColors)
        for (i in chart.knots.indices) assertEquals(chart.knots[i].argb, shown[i])
        // With every string in one color, every knot shows it.
        assertTrue(chart.shownWith(IntArray(chart.strings) { c }).all { it == c })
    }

    @Test
    fun `a knot type set by hand is kept`() {
        val cells = ShortArray(2 * 4) { 1 }
        val chart = ok(KnotChartBuilder.build(cells, 2, 4, KnotStyle.NORMAL, emptyMap(), mapOf(1 * 2 + 0 to KnotKind.FB), ::argbOf))
        val knot = chart.knots.first { it.row == 1 }
        assertEquals(KnotKind.FB, knot.kind)
        assertConsistent(chart)
        val alpha = KnotChartBuilder.build(cells, 2, 4, KnotStyle.ALPHA, emptyMap(), mapOf(0 to KnotKind.FB), ::argbOf)
        assertTrue(alpha is KnotResult.Failed)
    }

    @Test
    fun `wide charts made from real knots can be knotted in the normal style`() {
        var found = 0
        repeat(10) { seed ->
            val random = Random(seed.toLong())
            val width = 6
            val height = 24
            val strings = IntArray(2 * width) { 1 + random.nextInt(3) }
            val position = IntArray(2 * width) { it }
            val cells = ShortArray(width * height)
            for (y in 0 until height) {
                for (k in 0 until (if (y % 2 == 0) width else width - 1)) {
                    val p = 2 * k + y % 2
                    val left = position[p]
                    val right = position[p + 1]
                    val kind = KnotKind.entries[random.nextInt(4)]
                    cells[y * width + k] = strings[if (kind.showsLeft) left else right].toShort()
                    if (kind.swaps) {
                        position[p] = right
                        position[p + 1] = left
                    }
                }
            }
            val result = KnotChartBuilder.build(cells, width, height, KnotStyle.NORMAL, ::argbOf)
            if (result is KnotResult.Ok) {
                assertConsistent(result.chart)
                found++
            }
        }
        assertTrue("only $found of 10 charts were found", found >= 9)
    }

    @Test
    fun `a bare chart has all strings and knots in one color`() {
        val chart = KnotChartBuilder.blank(3, 4, c)!!
        assertEquals(6, chart.strings)
        assertEquals(3 + 2 + 3 + 2, chart.knots.size)
        assertTrue(chart.knots.all { it.argb == c })
    }

    @Test
    fun `too many colors and big patterns are refused`() {
        val many = KnotChartBuilder.build(ShortArray(14) { (it + 1).toShort() }, 7, 2, KnotStyle.ALPHA) { 0xFF000000.toInt() + it }
        assertEquals(KnotProblem.TooManyColors(13), (many as KnotResult.Failed).problem)
        val wide = KnotChartBuilder.build(ShortArray(21) { 1 }, 21, 1, KnotStyle.ALPHA, ::argbOf)
        assertEquals(KnotProblem.TooBig, (wide as KnotResult.Failed).problem)
    }

    @Test
    fun `three color stripes can be knotted in the normal style`() {
        val cells = ShortArray(12) { (it % 3 + 1).toShort() }
        assertConsistent(ok(KnotChartBuilder.build(cells, 3, 4, KnotStyle.NORMAL, ::argbOf)))
    }

    @Test
    fun `any three color drawing gives a consistent chart or is refused in both styles`() {
        val random = Random(5)
        repeat(30) {
            val width = 2 + random.nextInt(4)
            val height = 2 + random.nextInt(6)
            val cells = ShortArray(width * height) { (1 + random.nextInt(3)).toShort() }
            for (style in KnotStyle.entries) {
                when (val result = KnotChartBuilder.build(cells, width, height, style, ::argbOf)) {
                    is KnotResult.Ok -> assertConsistent(result.chart)
                    is KnotResult.Failed -> assertEquals(KnotProblem.CannotBeKnotted, result.problem)
                }
            }
        }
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
            assertConsistent(ok(KnotChartBuilder.build(cells, width, height, KnotStyle.ALPHA, ::argbOf)))
        }
    }

    @Test
    fun `any two color drawing gives a consistent chart or is refused`() {
        val random = Random(11)
        repeat(60) {
            val width = 2 + random.nextInt(5)
            val height = 2 + random.nextInt(8)
            val cells = ShortArray(width * height) { (1 + random.nextInt(2)).toShort() }
            when (val result = KnotChartBuilder.build(cells, width, height, KnotStyle.ALPHA, ::argbOf)) {
                is KnotResult.Ok -> assertConsistent(result.chart)
                is KnotResult.Failed -> assertEquals(KnotProblem.CannotBeKnotted, result.problem)
            }
        }
    }

    @Test
    fun `written steps follow the strings through the swaps`() {
        val chart = ok(KnotChartBuilder.build(ShortArray(6) { 1 }, 2, 3, KnotStyle.ALPHA, ::argbOf))
        val rows = KnotInstructions.rows(chart)
        assertEquals(3, rows.size)
        // One color only, so every string is A: row 1 ties two pairs, row 2 one pair.
        assertEquals("AA \u2198   AA \u2198", rows[0])
        assertEquals("AA \u2198", rows[1])
    }

    @Test
    fun `string letters run on after Z`() {
        assertEquals("A", KnotInstructions.stringLetter(0))
        assertEquals("Z", KnotInstructions.stringLetter(25))
        assertEquals("AA", KnotInstructions.stringLetter(26))
    }

    @Test
    fun `a pinned string starts in its color or the chart is refused`() {
        val cells = ShortArray(12) { (it % 3 + 1).toShort() }
        for (style in KnotStyle.entries) {
            val free = ok(KnotChartBuilder.build(cells, 3, 4, style, ::argbOf))
            val wanted = free.stringColors[0]
            val other = free.knots.map { it.argb }.first { it != wanted }
            when (val pinned = KnotChartBuilder.build(cells, 3, 4, style, mapOf(0 to other), ::argbOf)) {
                is KnotResult.Ok -> {
                    assertEquals(other, pinned.chart.stringColors[0])
                    assertConsistent(pinned.chart)
                }
                is KnotResult.Failed -> assertEquals(KnotProblem.CannotBeKnotted, pinned.problem)
            }
        }
    }
}
