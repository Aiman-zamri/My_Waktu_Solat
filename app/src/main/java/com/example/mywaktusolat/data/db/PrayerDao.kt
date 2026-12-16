package com.example.mywaktusolat.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

/**
 * Data Access Object (DAO) providing Room database queries for prayer timetable data.
 */
@Dao
interface PrayerDao {

    /**
     * Inserts or updates monthly prayer entity records in Room SQLite.
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPrayers(prayers: List<PrayerEntity>)

    /**
     * Queries cached monthly prayer times for a specific zone, year, and month.
     */
    @Query("SELECT * FROM prayer_times WHERE zone = :zone AND year = :year AND monthNumber = :monthNumber ORDER BY day ASC")
    suspend fun getMonthlyPrayers(zone: String, year: Int, monthNumber: Int): List<PrayerEntity>

    /**
     * Queries prayer times for a specific single day.
     */
    @Query("SELECT * FROM prayer_times WHERE zone = :zone AND year = :year AND monthNumber = :monthNumber AND day = :day LIMIT 1")
    suspend fun getPrayerForDay(zone: String, year: Int, monthNumber: Int, day: Int): PrayerEntity?
}
