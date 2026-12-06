package com.example.stitchgrid.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PatternRulesTest {

    @Test
    fun `accepts sizes inside the limits`() {
        assertEquals(1, PatternRules.parseSize("1"))
        assertEquals(50, PatternRules.parseSize("50"))
        assertEquals(250, PatternRules.parseSize(" 250 "))
    }

    @Test
    fun `rejects sizes outside the limits or not numbers`() {
        listOf("", "0", "251", "-5", "abc", "1.5").forEach {
            assertNull("'$it' should be rejected", PatternRules.parseSize(it))
        }
    }

    @Test
    fun `blank names are invalid`() {
        assertFalse(PatternRules.isValidName(""))
        assertFalse(PatternRules.isValidName("   "))
        assertTrue(PatternRules.isValidName("Heart"))
    }

    @Test
    fun `names are trimmed and capped`() {
        assertEquals("Heart", PatternRules.normalizeName("  Heart  "))
        assertEquals(PatternRules.MAX_NAME_LENGTH, PatternRules.normalizeName("a".repeat(100)).length)
    }
}
