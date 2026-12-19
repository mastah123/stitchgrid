package com.example.stitchgrid.domain.imaging

import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sqrt

/** One direction of a grid: [count] cells of [period] pixels, the first starting at [start] (may be below 0). */
class GridAxis(val start: Double, val period: Double, val count: Int) {
    fun cellStart(index: Int): Double = start + index * period
}

/**
 * Finds the cell size and position along one direction of a picture.
 * Works on grids of any look: blocks, charts with grid lines, round beads, stitched fabric and
 * slightly blurred or JPEG pictures. The cell size comes from the repeat of the edges in the picture;
 * the exact size and offset are those where the colors inside each cell vary least.
 */
internal object GridAxisFinder {
    private const val EDGE_LINES = 256
    private const val SCORE_LINES = 64
    private const val MIN_PERIOD = 4
    private const val MIN_CORRELATION = 0.3
    private const val PEAK_SHARE = 0.6
    private const val NARROW_WINDOW = 0.3
    private const val WIDE_WINDOW = 0.4
    private const val COARSE_STEP = 0.005
    private const val FINE_STEP = 0.0005

    /** The grid along [horizontal] (columns) or the other direction (rows); null when no repeat is found. */
    fun find(image: RgbaImage, horizontal: Boolean): GridAxis? {
        val guess = periodGuess(Signal.of(image, horizontal, EDGE_LINES)) ?: return null
        return refine(Signal.of(image, horizontal, SCORE_LINES), guess.toDouble())
    }

    /** Cells of [period] for a direction without any edges of its own, starting at the picture edge. */
    fun withPeriod(length: Int, period: Double): GridAxis = cells(length, period, 0.0)

    /** The picture's pixels along one direction: [lines] sampled rows (or columns), each [length] long. */
    private class Signal(val lines: Int, val length: Int, val data: IntArray) {
        companion object {
            fun of(image: RgbaImage, horizontal: Boolean, maxLines: Int): Signal {
                val length = if (horizontal) image.width else image.height
                val across = if (horizontal) image.height else image.width
                val lines = min(across, maxLines)
                val data = IntArray(lines * length)
                for (l in 0 until lines) {
                    val fixed = if (lines == 1) 0 else (l.toLong() * (across - 1) / (lines - 1)).toInt()
                    for (i in 0 until length) {
                        data[l * length + i] = if (horizontal) {
                            image.pixels[fixed * image.width + i]
                        } else {
                            image.pixels[i * image.width + fixed]
                        }
                    }
                }
                return Signal(lines, length, data)
            }
        }
    }

    private fun channelDistance(a: Int, b: Int): Int =
        abs((a ushr 24) - (b ushr 24)) +
            abs(((a shr 16) and 0xFF) - ((b shr 16) and 0xFF)) +
            abs(((a shr 8) and 0xFF) - ((b shr 8) and 0xFF)) +
            abs((a and 0xFF) - (b and 0xFF))

    /** The smallest clearly repeating distance between color changes, in pixels. */
    private fun periodGuess(signal: Signal): Int? {
        val n = signal.length
        val maxLag = n / 4
        if (maxLag < MIN_PERIOD + 1) return null
        val edges = DoubleArray(n)
        for (i in 1 until n) {
            var sum = 0L
            for (l in 0 until signal.lines) {
                sum += channelDistance(signal.data[l * n + i - 1], signal.data[l * n + i])
            }
            edges[i] = sum.toDouble() / signal.lines
        }
        val mean = edges.average()
        for (i in 0 until n) edges[i] -= mean

        val r = DoubleArray(maxLag + 2)
        for (lag in 1..maxLag + 1) {
            var ab = 0.0
            var aa = 0.0
            var bb = 0.0
            for (i in 0 until n - lag) {
                val a = edges[i]
                val b = edges[i + lag]
                ab += a * b
                aa += a * a
                bb += b * b
            }
            val den = sqrt(aa * bb)
            r[lag] = if (den > 0.0) ab / den else 0.0
        }
        val peaks = (MIN_PERIOD..maxLag).filter { r[it] > r[it - 1] && r[it] >= r[it + 1] }
        if (peaks.isEmpty()) return null
        val best = peaks.maxOf { r[it] }
        if (best < MIN_CORRELATION) return null
        return peaks.firstOrNull { r[it] >= PEAK_SHARE * best }
    }

    private class Fit(val score: Double, val period: Double, val phase: Double)

    /** Tries sizes close to [guess] and every offset; keeps the one where cell contents vary least. */
    private fun refine(signal: Signal, guess: Double): GridAxis {
        var best = Fit(Double.MAX_VALUE, guess, 0.0)
        var f = 0.94
        while (f <= 1.0601) {
            best = search(signal, guess * f, 0.0, guess * f, max(0.5, guess * f / 60), best)
            f += COARSE_STEP
        }
        val center = best
        var g = -COARSE_STEP
        while (g <= COARSE_STEP + 1e-9) {
            val p = center.period * (1 + g)
            best = search(signal, p, center.phase - 1.0, center.phase + 1.0, 0.25, best)
            g += FINE_STEP
        }
        return cells(signal.length, best.period, best.phase)
    }

    private fun search(signal: Signal, period: Double, from: Double, to: Double, step: Double, current: Fit): Fit {
        var best = current
        var phi = from
        val end = if (from == 0.0) period else to
        while (phi < end) {
            val wrapped = ((phi % period) + period) % period
            val s = score(signal, period, wrapped)
            if (s < best.score - 1e-9) best = Fit(s, period, wrapped)
            phi += step
        }
        return best
    }

    /**
     * Color deviation inside the central part of every cell. Low means the cells fit. Two window sizes are
     * added so the best fit lies in the middle of the range of fits, not at its edge.
     */
    private fun score(signal: Signal, p: Double, phi: Double): Double =
        deviation(signal, p, phi, NARROW_WINDOW) + deviation(signal, p, phi, WIDE_WINDOW)

    private fun deviation(signal: Signal, p: Double, phi: Double, window: Double): Double {
        val n = signal.length
        var total = 0.0
        var count = 0L
        var k = -1
        while (phi + k * p < n) {
            val c = phi + (k + 0.5) * p
            val lo = ceil(c - window * p).toInt()
            val hi = floor(c + window * p).toInt()
            k++
            val lo2 = max(lo, 0)
            val hi2 = min(hi, n - 1)
            val clipped = hi2 - lo2 + 1
            if (hi2 < lo2 || clipped < max(2.0, 0.3 * (hi - lo + 1))) continue
            for (l in 0 until signal.lines) {
                val base = l * n
                var sa = 0L
                var sr = 0L
                var sg = 0L
                var sb = 0L
                for (i in lo2..hi2) {
                    val v = signal.data[base + i]
                    sa += v ushr 24
                    sr += (v shr 16) and 0xFF
                    sg += (v shr 8) and 0xFF
                    sb += v and 0xFF
                }
                val ma = sa.toDouble() / clipped
                val mr = sr.toDouble() / clipped
                val mg = sg.toDouble() / clipped
                val mb = sb.toDouble() / clipped
                for (i in lo2..hi2) {
                    val v = signal.data[base + i]
                    total += abs((v ushr 24) - ma) + abs(((v shr 16) and 0xFF) - mr) +
                        abs(((v shr 8) and 0xFF) - mg) + abs((v and 0xFF) - mb)
                }
                count += clipped
            }
        }
        return if (count == 0L) Double.MAX_VALUE else total / count
    }

    /** The cells that lie at least half inside the picture. */
    private fun cells(length: Int, period: Double, phase: Double): GridAxis {
        var first = Double.NaN
        var count = 0
        var k = -1
        while (phase + k * period < length) {
            val a = phase + k * period
            val overlap = min(a + period, length.toDouble()) - max(a, 0.0)
            if (overlap >= 0.5 * period) {
                if (count == 0) first = a
                count++
            }
            k++
        }
        return GridAxis(if (count == 0) 0.0 else first, period, count)
    }
}
