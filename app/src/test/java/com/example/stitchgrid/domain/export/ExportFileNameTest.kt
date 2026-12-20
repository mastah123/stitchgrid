package com.example.stitchgrid.domain.export

import org.junit.Assert.assertEquals
import org.junit.Test

class ExportFileNameTest {
    @Test
    fun `plain names are kept`() = assertEquals("Red Heart-2", ExportFileName.base("  Red Heart-2 "))

    @Test
    fun `unsafe characters are replaced`() = assertEquals("a_b_c", ExportFileName.base("a/b:c"))

    @Test
    fun `an empty name becomes pattern`() = assertEquals("pattern", ExportFileName.base("   "))
}
