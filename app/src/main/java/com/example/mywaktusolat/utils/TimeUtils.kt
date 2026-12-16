package com.example.mywaktusolat.utils

import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * TimeUtils provides timezone-aware date and time formatting utilities.
 */
object TimeUtils {
    // Malaysian local timezone (Asia/Kuala_Lumpur)
    private val TIME_ZONE = ZoneId.of("Asia/Kuala_Lumpur")

    // Time formatter (e.g. "05:48 AM")
    private val TIME_FORMATTER = DateTimeFormatter.ofPattern("hh:mm a", Locale.ENGLISH)

    // Full date formatter (e.g. "Sunday, 13 December 2026")
    private val DATE_FORMATTER = DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", Locale.ENGLISH)

    /**
     * Converts Unix epoch timestamp in seconds to formatted local time string.
     */
    fun formatTime(epochSeconds: Long): String {
        return try {
            Instant.ofEpochSecond(epochSeconds).atZone(TIME_ZONE).format(TIME_FORMATTER)
        } catch (e: Exception) {
            "--:--"
        }
    }

    /**
     * Converts Unix epoch timestamp in seconds to formatted Gregorian date string.
     */
    fun formatDate(epochSeconds: Long): String {
        return try {
            Instant.ofEpochSecond(epochSeconds).atZone(TIME_ZONE).format(DATE_FORMATTER)
        } catch (e: Exception) {
            ""
        }
    }

    /**
     * Formats remaining milliseconds into hh:mm:ss countdown string.
     */
    fun formatCountdown(millisUntil: Long): String {
        if (millisUntil <= 0) return "00:00:00"
        val totalSeconds = millisUntil / 1000
        val hours = totalSeconds / 3600
        val minutes = (totalSeconds % 3600) / 60
        val seconds = totalSeconds % 60
        return String.format(Locale.ENGLISH, "%02d:%02d:%02d", hours, minutes, seconds)
    }
}
