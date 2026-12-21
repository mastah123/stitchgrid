package com.example.stitchgrid.domain.reference

import org.junit.Assert.assertEquals
import org.junit.Test

class ReferenceLayoutTest {

    @Test
    fun `stretch covers the whole grid`() {
        assertEquals(ReferenceBox(0f, 0f, 20f, 10f), ReferenceLayout.place(20, 10, 300, 300, stretch = true))
    }

    @Test
    fun `fit keeps the shape and centres a wide picture`() {
        assertEquals(ReferenceBox(0f, 5f, 20f, 10f), ReferenceLayout.place(20, 20, 200, 100, stretch = false))
    }

    @Test
    fun `fit centres a tall picture sideways`() {
        assertEquals(ReferenceBox(5f, 0f, 10f, 20f), ReferenceLayout.place(20, 20, 100, 200, stretch = false))
    }

    @Test
    fun `a picture without size falls back to the grid`() {
        assertEquals(ReferenceBox(0f, 0f, 8f, 8f), ReferenceLayout.place(8, 8, 0, 0, stretch = false))
    }

    @Test
    fun `strength stays within limits`() {
        assertEquals(10, ReferenceSettings().withOpacity(0).opacityPercent)
        assertEquals(90, ReferenceSettings().withOpacity(500).opacityPercent)
        assertEquals(55, ReferenceSettings().withOpacity(55).opacityPercent)
    }
}
