package com.zipsync.app

import com.zipsync.app.install.ApkVersion
import com.zipsync.app.install.VersionCompare
import com.zipsync.app.model.TokenExpiry
import com.zipsync.app.model.TokenGuideText
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TokenGuideTest {
    private val day = 86_400_000L
    private val expiry = TokenExpiry.parse("2026-03-05 00:00:00 UTC")!!

    @Test
    fun parsesGitHubDates() {
        assertEquals(1_772_668_800_000L, expiry)
        assertNull(TokenExpiry.parse(null))
        assertNull(TokenExpiry.parse("soon"))
    }

    @Test
    fun describesDaysLeft() {
        assertEquals("Expires in 83 days", TokenExpiry.describe(expiry, expiry - 83 * day - 1000))
        assertEquals("Expires in 1 day", TokenExpiry.describe(expiry, expiry - day - 1000))
        assertEquals("Expires in less than a day", TokenExpiry.describe(expiry, expiry - 3_600_000))
        assertEquals("Token expired. Create a new one.", TokenExpiry.describe(expiry, expiry + 1))
    }

    @Test
    fun warnsAWeekBefore() {
        assertFalse(TokenExpiry.isSoon(expiry, expiry - 8 * day))
        assertTrue(TokenExpiry.isSoon(expiry, expiry - 7 * day))
        assertTrue(TokenExpiry.isSoon(expiry, expiry + day))
    }

    @Test
    fun guideNamesTheRequiredPermissions() {
        val text = TokenGuideText.copyText()
        assertTrue(text.contains("Contents: Read and write"))
        assertTrue(text.contains("Workflows: Read and write"))
        assertTrue(text.contains("Actions: Read-only"))
        assertTrue(TokenGuideText.TOKEN_URL.startsWith("https://github.com/settings/"))
    }

    @Test
    fun comparesInstalledAndBuiltVersions() {
        assertEquals("Not installed", VersionCompare.relation(null, 10))
        assertEquals("Update available", VersionCompare.relation(9, 10))
        assertEquals("Up to date", VersionCompare.relation(10, 10))
        assertEquals("A newer version is installed", VersionCompare.relation(11, 10))
        assertEquals("0.8.0 (code 10)", ApkVersion("x.y", "0.8.0", 10).label)
        assertEquals("code 10", ApkVersion("x.y", null, 10).label)
    }
}
