package com.example.mywaktusolat

import android.app.Application
import com.example.mywaktusolat.data.api.RetrofitClient
import com.example.mywaktusolat.data.db.AppDatabase
import com.example.mywaktusolat.data.pref.PreferencesManager
import com.example.mywaktusolat.data.repository.PrayerRepository

/**
 * Custom Application class for My Waktu Solat.
 * Serves as the central entry point for process-wide initialization and dependency management.
 */
class MyWaktuSolatApp : Application() {

    // Process-wide Room SQLite database instance
    lateinit var database: AppDatabase
        private set

    // Central data repository for fetching API data and caching to Room DB
    lateinit var repository: PrayerRepository
        private set

    // SharedPreferences manager for user zone preferences and notification toggles
    lateinit var preferencesManager: PreferencesManager
        private set

    /**
     * Called when the application process is starting before any Activity or Fragment.
     * Initializes singletons needed throughout the application lifecycle.
     */
    override fun onCreate() {
        super.onCreate()
        // Initialize Room Database singleton
        database = AppDatabase.getInstance(this)
        // Initialize SharedPreferences helper
        preferencesManager = PreferencesManager(this)
        // Instantiate repository wiring API, Prayer DAO, and Zone DAO together
        repository = PrayerRepository(
            api = RetrofitClient.api,
            prayerDao = database.prayerDao(),
            zoneDao = database.zoneDao()
        )
    }
}
