package com.example.mywaktusolat.data.model

data class PrayerDisplayItem(
    val key: String,
    val nameMalay: String,
    val timestamp: Long,
    val formattedTime: String,
    val isNext: Boolean = false
)
