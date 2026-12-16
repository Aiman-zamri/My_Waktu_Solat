package com.example.mywaktusolat.data.repository

import com.example.mywaktusolat.data.api.WaktuSolatApi
import com.example.mywaktusolat.data.db.PrayerDao
import com.example.mywaktusolat.data.db.PrayerEntity
import com.example.mywaktusolat.data.db.ZoneDao
import com.example.mywaktusolat.data.db.ZoneEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Generic sealed class representing network/database operation states.
 */
sealed class Resource<out T> {
    data class Success<out T>(val data: T, val isOffline: Boolean = false) : Resource<T>()
    data class Error(val message: String) : Resource<Nothing>()
    object Loading : Resource<Nothing>()
}

/**
 * Repository pattern implementation mediating between remote Waktu Solat REST API
 * and local Room SQLite Database cache.
 */
class PrayerRepository(
    private val api: WaktuSolatApi,         // Retrofit API service
    private val prayerDao: PrayerDao,       // Room DAO for prayer times
    private val zoneDao: ZoneDao            // Room DAO for Malaysian zones
) {

    /**
     * Fetches monthly prayer times for a specified zone, year, and month.
     * Attempts network call first; on success, caches results to Room SQLite.
     * On failure or offline mode, falls back gracefully to Room cached data.
     */
    suspend fun getMonthlyPrayerTimes(
        zoneCode: String,
        year: Int,
        monthNumber: Int
    ): Resource<List<PrayerEntity>> = withContext(Dispatchers.IO) {
        try {
            // Step 1: Attempt REST API call
            val response = api.getMonthlyPrayerTimes(zoneCode)
            if (response.isSuccessful && response.body() != null) {
                val prayerResponse = response.body()!!
                // Step 2: Map raw API JSON response into Room PrayerEntity objects
                val entities = prayerResponse.prayers.map { raw ->
                    PrayerEntity(
                        zone = zoneCode,
                        year = prayerResponse.year,
                        monthNumber = prayerResponse.monthNumber,
                        day = raw.day,
                        hijri = raw.hijri,
                        imsak = raw.imsak,
                        fajr = raw.fajr,
                        syuruk = raw.syuruk,
                        dhuha = raw.dhuha,
                        dhuhr = raw.dhuhr,
                        asr = raw.asr,
                        maghrib = raw.maghrib,
                        isha = raw.isha
                    )
                }
                // Step 3: Cache fetched schedule into Room SQLite Database
                prayerDao.insertPrayers(entities)
                Resource.Success(entities, isOffline = false)
            } else {
                // API returned non-200; attempt fallback to cached Room DB data
                val cached = prayerDao.getMonthlyPrayers(zoneCode, year, monthNumber)
                if (cached.isNotEmpty()) {
                    Resource.Success(cached, isOffline = true)
                } else {
                    Resource.Error("API Error (${response.code()}): ${response.message()}")
                }
            }
        } catch (e: Exception) {
            // Network failure (offline/no internet); fallback to local Room DB cache
            val cached = prayerDao.getMonthlyPrayers(zoneCode, year, monthNumber)
            if (cached.isNotEmpty()) {
                Resource.Success(cached, isOffline = true)
            } else {
                Resource.Error(e.localizedMessage ?: "Network error occurred.")
            }
        }
    }

    /**
     * Fetches all available Malaysian zones from API or local Room database cache.
     */
    suspend fun getZones(): Resource<List<ZoneEntity>> = withContext(Dispatchers.IO) {
        try {
            val response = api.getZones()
            if (response.isSuccessful && response.body() != null) {
                val zoneItems = response.body()!!
                val entities = zoneItems.map {
                    ZoneEntity(jakimCode = it.jakimCode, negeri = it.negeri, daerah = it.daerah)
                }
                zoneDao.insertZones(entities)
                Resource.Success(entities, isOffline = false)
            } else {
                val cached = zoneDao.getAllZones()
                if (cached.isNotEmpty()) Resource.Success(cached, isOffline = true)
                else Resource.Error("Failed to fetch zone list.")
            }
        } catch (e: Exception) {
            val cached = zoneDao.getAllZones()
            if (cached.isNotEmpty()) Resource.Success(cached, isOffline = true)
            else Resource.Error(e.localizedMessage ?: "Network error occurred.")
        }
    }
}
