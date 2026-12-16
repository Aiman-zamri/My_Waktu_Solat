package com.example.mywaktusolat.data.db

import androidx.room.Entity

/**
 * Room SQLite Entity representing daily prayer times for a specific zone, year, month, and day.
 */
@Entity(
    tableName = "prayer_times",
    primaryKeys = ["zone", "year", "monthNumber", "day"]
)
data class PrayerEntity(
    val zone: String,        // JAKIM zone code (e.g. TRG01)
    val year: Int,           // Year (e.g. 2026)
    val monthNumber: Int,    // Month number (1..12)
    val day: Int,            // Day of month (1..31)
    val hijri: String,       // Hijri calendar string (e.g. 1448-07-03)
    val imsak: Long,         // Imsak time as Unix epoch seconds
    val fajr: Long,          // Subuh time as Unix epoch seconds
    val syuruk: Long,        // Syuruk time as Unix epoch seconds
    val dhuha: Long,         // Dhuha time as Unix epoch seconds
    val dhuhr: Long,         // Zohor time as Unix epoch seconds
    val asr: Long,           // Asar time as Unix epoch seconds
    val maghrib: Long,       // Maghrib time as Unix epoch seconds
    val isha: Long,          // Isyak time as Unix epoch seconds
    val lastUpdated: Long = System.currentTimeMillis() // Epoch millis when cached
)
