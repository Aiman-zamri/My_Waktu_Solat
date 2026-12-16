package com.example.mywaktusolat.data.api

import com.example.mywaktusolat.data.model.PrayerResponse
import com.example.mywaktusolat.data.model.ZoneItem
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Path

interface WaktuSolatApi {
    @GET("zones")
    suspend fun getZones(): Response<List<ZoneItem>>

    @GET("v2/solat/{zoneCode}")
    suspend fun getMonthlyPrayerTimes(
        @Path("zoneCode") zoneCode: String
    ): Response<PrayerResponse>
}
