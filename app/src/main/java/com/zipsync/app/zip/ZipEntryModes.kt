package com.zipsync.app.zip

import java.io.File
import java.io.RandomAccessFile
import java.nio.ByteBuffer
import java.nio.ByteOrder

/** Reads Unix file modes from the zip central directory, which java.util.zip does not expose. */
object ZipEntryModes {
    private const val END_SIGNATURE = 0x06054b50
    private const val HEADER_SIGNATURE = 0x02014b50
    private const val UNIX = 3

    fun read(zip: File): Map<String, Int> = RandomAccessFile(zip, "r").use { file ->
        val tail = readAt(file, maxOf(0L, file.length() - 65_557), minOf(file.length(), 65_557L).toInt())
        val end = (tail.limit() - 22 downTo 0).firstOrNull { tail.getInt(it) == END_SIGNATURE }
            ?: return emptyMap()
        val size = tail.getInt(end + 12).toLong() and 0xffffffffL
        val offset = tail.getInt(end + 16).toLong() and 0xffffffffL
        if (offset + size > file.length() || size > 20_000_000) return emptyMap()

        val directory = readAt(file, offset, size.toInt())
        val modes = mutableMapOf<String, Int>()
        var at = 0
        while (at + 46 <= directory.limit() && directory.getInt(at) == HEADER_SIGNATURE) {
            val system = directory.get(at + 5).toInt()
            val nameLength = directory.getShort(at + 28).toInt() and 0xffff
            val extra = directory.getShort(at + 30).toInt() and 0xffff
            val comment = directory.getShort(at + 32).toInt() and 0xffff
            if (at + 46 + nameLength > directory.limit()) break
            if (system == UNIX) {
                val name = ByteArray(nameLength)
                directory.position(at + 46)
                directory.get(name)
                modes[String(name, Charsets.UTF_8)] = directory.getInt(at + 38) ushr 16
            }
            at += 46 + nameLength + extra + comment
        }
        modes
    }

    private fun readAt(file: RandomAccessFile, position: Long, length: Int): ByteBuffer {
        val bytes = ByteArray(length)
        file.seek(position)
        file.readFully(bytes)
        return ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN)
    }
}
