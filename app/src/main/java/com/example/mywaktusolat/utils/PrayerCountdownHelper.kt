package com.example.mywaktusolat.utils

import com.example.mywaktusolat.data.db.PrayerEntity
import com.example.mywaktusolat.data.model.PrayerDisplayItem

/**
 * Data class holding next prayer display details.
 */
data class NextPrayerInfo(
    val nameMalay: String,
    val targetTimestamp: Long,
    val isTomorrow: Boolean = false
)

/**
 * Utility calculating the next upcoming prayer time and highlighting the next prayer item.
 */
object PrayerCountdownHelper {

    /**
     * Determines which prayer is next relative to current time.
     * Handles rollover to Subuh tomorrow if current time is after today's Isyak.
     */
    fun getNextPrayer(
        todayPrayer: PrayerEntity,
        tomorrowPrayer: PrayerEntity?,
        nowSeconds: Long = System.currentTimeMillis() / 1000
    ): NextPrayerInfo {
        return when {
            nowSeconds < todayPrayer.fajr -> NextPrayerInfo("Subuh", todayPrayer.fajr)
            nowSeconds < todayPrayer.syuruk -> NextPrayerInfo("Syuruk", todayPrayer.syuruk)
            nowSeconds < todayPrayer.dhuhr -> NextPrayerInfo("Zohor", todayPrayer.dhuhr)
            nowSeconds < todayPrayer.asr -> NextPrayerInfo("Asar", todayPrayer.asr)
            nowSeconds < todayPrayer.maghrib -> NextPrayerInfo("Maghrib", todayPrayer.maghrib)
            nowSeconds < todayPrayer.isha -> NextPrayerInfo("Isyak", todayPrayer.isha)
            else -> {
                // Current time is after Isyak; next prayer is Subuh tomorrow
                val tomorrowFajr = tomorrowPrayer?.fajr ?: (todayPrayer.fajr + 86400)
                NextPrayerInfo("Subuh", tomorrowFajr, isTomorrow = true)
            }
        }
    }

    /**
     * Builds list of 6 prayer items for RecyclerView, setting `isNext = true` on the upcoming prayer item.
     */
    fun getDisplayList(
        todayPrayer: PrayerEntity,
        nextPrayerInfo: NextPrayerInfo
    ): List<PrayerDisplayItem> {
        val list = listOf(
            PrayerDisplayItem("FAJR", "Subuh", todayPrayer.fajr, TimeUtils.formatTime(todayPrayer.fajr)),
            PrayerDisplayItem("SYURUK", "Syuruk", todayPrayer.syuruk, TimeUtils.formatTime(todayPrayer.syuruk)),
            PrayerDisplayItem("DHUHR", "Zohor", todayPrayer.dhuhr, TimeUtils.formatTime(todayPrayer.dhuhr)),
            PrayerDisplayItem("ASR", "Asar", todayPrayer.asr, TimeUtils.formatTime(todayPrayer.asr)),
            PrayerDisplayItem("MAGHRIB", "Maghrib", todayPrayer.maghrib, TimeUtils.formatTime(todayPrayer.maghrib)),
            PrayerDisplayItem("ISHA", "Isyak", todayPrayer.isha, TimeUtils.formatTime(todayPrayer.isha))
        )

        return list.map { item ->
            val isNext = item.nameMalay.equals(nextPrayerInfo.nameMalay, ignoreCase = true) && !nextPrayerInfo.isTomorrow
            item.copy(isNext = isNext)
        }
    }
}
