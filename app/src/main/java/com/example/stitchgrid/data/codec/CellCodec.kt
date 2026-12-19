package com.example.stitchgrid.data.codec

/** Converts the cell grid to and from the compact byte form stored in the database. */
object CellCodec {
    /** Two bytes per cell, little endian. */
    fun encode(cells: ShortArray): ByteArray {
        val out = ByteArray(cells.size * 2)
        for (i in cells.indices) {
            val value = cells[i].toInt()
            out[i * 2] = (value and 0xFF).toByte()
            out[i * 2 + 1] = ((value shr 8) and 0xFF).toByte()
        }
        return out
    }

    fun decode(bytes: ByteArray, expectedCount: Int): ShortArray {
        require(bytes.size == expectedCount * 2) {
            "Expected ${expectedCount * 2} bytes of cell data, got ${bytes.size}"
        }
        val out = ShortArray(expectedCount)
        for (i in out.indices) {
            val low = bytes[i * 2].toInt() and 0xFF
            val high = bytes[i * 2 + 1].toInt()
            out[i] = ((high shl 8) or low).toShort()
        }
        return out
    }
}
