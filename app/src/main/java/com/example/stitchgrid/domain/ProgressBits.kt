package com.example.stitchgrid.domain

/** Helpers for the progress bitset: one bit per grid cell, set when the cell is done. */
object ProgressBits {
    fun create(cellCount: Int): ByteArray = ByteArray((cellCount + 7) / 8)

    fun isSet(bits: ByteArray, index: Int): Boolean {
        require(index in 0 until bits.size * 8) { "Bit index $index is out of range" }
        return (bits[index shr 3].toInt() and (1 shl (index and 7))) != 0
    }

    fun set(bits: ByteArray, index: Int, value: Boolean) {
        require(index in 0 until bits.size * 8) { "Bit index $index is out of range" }
        val byteIndex = index shr 3
        val mask = 1 shl (index and 7)
        val current = bits[byteIndex].toInt()
        bits[byteIndex] = (if (value) current or mask else current and mask.inv()).toByte()
    }

    fun count(bits: ByteArray): Int {
        var total = 0
        for (b in bits) total += Integer.bitCount(b.toInt() and 0xFF)
        return total
    }
}
