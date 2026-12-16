package com.example.mywaktusolat.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

/**
 * Data Access Object (DAO) for Malaysian zone definitions stored in Room SQLite.
 */
@Dao
interface ZoneDao {

    /**
     * Inserts or replaces Malaysian zone records in Room database.
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertZones(zones: List<ZoneEntity>)

    /**
     * Queries all stored Malaysian zones ordered alphabetically by JAKIM zone code.
     */
    @Query("SELECT * FROM zones ORDER BY jakimCode ASC")
    suspend fun getAllZones(): List<ZoneEntity>
}
