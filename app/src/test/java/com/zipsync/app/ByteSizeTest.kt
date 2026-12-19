package com.zipsync.app

import com.zipsync.app.model.ByteSize
import org.junit.Assert.assertEquals
import org.junit.Test

class ByteSizeTest {
    @Test fun smallSizesAreKilobytes() {
        assertEquals("1 KB", ByteSize.format(1))
        assertEquals("850 KB", ByteSize.format(850L * 1024))
    }

    @Test fun megabytesHaveOneDecimal() {
        assertEquals("12.4 MB", ByteSize.format((12.4 * 1024 * 1024).toLong()))
        assertEquals("1.0 MB", ByteSize.format(1024L * 1024))
    }

    @Test fun gigabytesAndEmpty() {
        assertEquals("1.50 GB", ByteSize.format((1.5 * 1024 * 1024 * 1024).toLong()))
        assertEquals("0 KB", ByteSize.format(0))
    }
}
