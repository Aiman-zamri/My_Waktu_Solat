package com.example.mywaktusolat.data.model

import com.google.gson.annotations.SerializedName

data class PrayerResponse(
    @SerializedName("zone") val zone: String,
    @SerializedName("year") val year: Int,
    @SerializedName("month") val month: String,
    @SerializedName("month_number") val monthNumber: Int,
    @SerializedName("prayers") val prayers: List<DayPrayerRaw>
)

data class DayPrayerRaw(
    @SerializedName("day") val day: Int,
    @SerializedName("hijri") val hijri: String,
    @SerializedName("imsak") val imsak: Long,
    @SerializedName("fajr") val fajr: Long,
    @SerializedName("syuruk") val syuruk: Long,
    @SerializedName("dhuha") val dhuha: Long,
    @SerializedName("dhuhr") val dhuhr: Long,
    @SerializedName("asr") val asr: Long,
    @SerializedName("maghrib") val maghrib: Long,
    @SerializedName("isha") val isha: Long
)
