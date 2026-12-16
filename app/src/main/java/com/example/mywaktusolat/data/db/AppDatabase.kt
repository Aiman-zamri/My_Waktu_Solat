package com.example.mywaktusolat.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

/**
 * Room Database class serving as the main access point to the underlying SQLite database (`waktu_solat_db`).
 */
@Database(entities = [PrayerEntity::class, ZoneEntity::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {

    // Abstract getter for PrayerDao
    abstract fun prayerDao(): PrayerDao

    // Abstract getter for ZoneDao
    abstract fun zoneDao(): ZoneDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        /**
         * Returns thread-safe singleton instance of AppDatabase.
         */
        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "waktu_solat_db"
                ).fallbackToDestructiveMigration()
                 .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
