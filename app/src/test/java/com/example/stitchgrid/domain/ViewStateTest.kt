package com.example.stitchgrid.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ViewStateTest {
    @Test
    fun roundTrips() {
        val v = ViewState(24.5f, 3.25f, 10f)
        assertEquals(v, ViewState.decode(v.encode()))
    }

    @Test
    fun brokenTextGivesNull() {
        assertNull(ViewState.decode(null))
        assertNull(ViewState.decode(""))
        assertNull(ViewState.decode("1,2"))
        assertNull(ViewState.decode("a,b,c"))
        assertNull(ViewState.decode("0,1,1"))
        assertNull(ViewState.decode("NaN,1,1"))
        assertNull(ViewState.decode("5,Infinity,1"))
    }
}
