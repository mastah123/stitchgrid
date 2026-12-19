package com.zipsync.app.model

import java.time.LocalDateTime
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter

/** Reads and describes the expiry date GitHub reports for a token. */
object TokenExpiry {
    private const val DAY = 86_400_000L
    const val WARN_DAYS = 7
    private val format = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")

    /** GitHub sends dates like "2026-03-05 00:00:00 UTC". Returns epoch milliseconds, or null. */
    fun parse(text: String?): Long? {
        val clean = text?.trim()?.removeSuffix("UTC")?.trim() ?: return null
        return runCatching { LocalDateTime.parse(clean, format).toInstant(ZoneOffset.UTC).toEpochMilli() }.getOrNull()
    }

    fun describe(expiresAt: Long, now: Long): String {
        val left = expiresAt - now
        return when {
            left <= 0 -> "Token expired. Create a new one."
            left < DAY -> "Expires in less than a day"
            left / DAY == 1L -> "Expires in 1 day"
            else -> "Expires in ${left / DAY} days"
        }
    }

    /** True when the token has expired or has [WARN_DAYS] days or fewer left. */
    fun isSoon(expiresAt: Long, now: Long): Boolean = expiresAt - now <= WARN_DAYS * DAY
}
