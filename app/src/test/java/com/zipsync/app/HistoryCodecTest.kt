package com.zipsync.app

import com.zipsync.app.git.CommitEntry
import com.zipsync.app.git.HistoryCodec
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class HistoryCodecTest {
    private val entries = listOf(
        CommitEntry("abc1234def", "Add thing", 1_700_000_000_000L, true, "mastah123", 10, 2),
        CommitEntry("fff0000aaa", "Fix \"quote\" and ünïcode", 1_700_000_100_000L, false),
    )

    @Test fun roundTripKeepsEverything() {
        assertEquals(entries, HistoryCodec.decode(HistoryCodec.encode(entries)))
    }

    @Test fun emptyListRoundTrips() {
        assertEquals(emptyList<CommitEntry>(), HistoryCodec.decode(HistoryCodec.encode(emptyList())))
    }

    @Test fun damagedOrMissingTextGivesNull() {
        assertNull(HistoryCodec.decode(null))
        assertNull(HistoryCodec.decode(""))
        assertNull(HistoryCodec.decode("{not json"))
        assertNull(HistoryCodec.decode("[{\"id\":\"x\"}]"))
    }
}
