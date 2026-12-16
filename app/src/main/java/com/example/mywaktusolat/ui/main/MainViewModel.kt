package com.example.mywaktusolat.ui.main

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.mywaktusolat.MyWaktuSolatApp
import com.example.mywaktusolat.data.db.PrayerEntity
import com.example.mywaktusolat.data.model.PrayerDisplayItem
import com.example.mywaktusolat.data.repository.Resource
import com.example.mywaktusolat.utils.NextPrayerInfo
import com.example.mywaktusolat.utils.PrayerCountdownHelper
import com.example.mywaktusolat.utils.TimeUtils
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.time.LocalDate

/**
 * MainViewModel handles business logic and UI state management for the Home screen.
 * Survives Activity/Fragment configuration changes (such as screen rotation) without losing state.
 */
class MainViewModel(application: Application) : AndroidViewModel(application) {

    // References to App singletons
    private val app = application as MyWaktuSolatApp
    private val repository = app.repository
    private val pref = app.preferencesManager

    // LiveData for zone information
    private val _zoneCode = MutableLiveData<String>()
    val zoneCode: LiveData<String> = _zoneCode

    private val _zoneName = MutableLiveData<String>()
    val zoneName: LiveData<String> = _zoneName

    private val _zoneState = MutableLiveData<String>()
    val zoneState: LiveData<String> = _zoneState

    // LiveData holding formatted list of prayer display items for RecyclerView
    private val _prayerList = MutableLiveData<List<PrayerDisplayItem>>()
    val prayerList: LiveData<List<PrayerDisplayItem>> = _prayerList

    // LiveData holding next prayer information (name, target Unix timestamp)
    private val _nextPrayerInfo = MutableLiveData<NextPrayerInfo?>()
    val nextPrayerInfo: LiveData<NextPrayerInfo?> = _nextPrayerInfo

    // LiveData holding the formatted live countdown string (e.g. "00:45:12")
    private val _countdownText = MutableLiveData<String>()
    val countdownText: LiveData<String> = _countdownText

    // LiveData holding Hijri date string
    private val _hijriDateText = MutableLiveData<String>()
    val hijriDateText: LiveData<String> = _hijriDateText

    // LiveData holding Gregorian formatted date string
    private val _gregorianDateText = MutableLiveData<String>()
    val gregorianDateText: LiveData<String> = _gregorianDateText

    // LiveData UI loading and offline indicators
    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _isOffline = MutableLiveData<Boolean>()
    val isOffline: LiveData<Boolean> = _isOffline

    private val _errorMessage = MutableLiveData<String?>()
    val errorMessage: LiveData<String?> = _errorMessage

    // Background coroutine Job for the 1-second countdown ticker
    private var tickerJob: Job? = null

    // Room SQLite cached entities for today and tomorrow
    private var todayPrayerEntity: PrayerEntity? = null
    private var tomorrowPrayerEntity: PrayerEntity? = null

    init {
        // Load prayer schedule data on ViewModel instantiation
        loadData()
    }

    /**
     * Loads monthly prayer times for the user's selected zone from Repository.
     * Updates LiveData observed by HomeFragment.
     */
    fun loadData() {
        val currentZone = pref.selectedZoneCode
        _zoneCode.value = currentZone
        _zoneName.value = pref.selectedZoneName
        _zoneState.value = pref.selectedZoneState

        val now = LocalDate.now()
        val year = now.year
        val month = now.monthValue
        val day = now.dayOfMonth

        _isLoading.value = true
        _errorMessage.value = null

        viewModelScope.launch {
            val resource = repository.getMonthlyPrayerTimes(currentZone, year, month)
            _isLoading.value = false

            when (resource) {
                is Resource.Success -> {
                    _isOffline.value = resource.isOffline
                    val monthPrayers = resource.data
                    todayPrayerEntity = monthPrayers.find { it.day == day }
                    tomorrowPrayerEntity = monthPrayers.find { it.day == day + 1 }

                    todayPrayerEntity?.let { today ->
                        _hijriDateText.value = today.hijri
                        _gregorianDateText.value = TimeUtils.formatDate(today.fajr)
                        updateNextPrayerAndList()
                        startCountdownTicker()
                    } ?: run {
                        _errorMessage.value = "No prayer times available for today."
                    }
                }
                is Resource.Error -> {
                    _isOffline.value = true
                    _errorMessage.value = resource.message
                }
                is Resource.Loading -> {
                    _isLoading.value = true
                }
            }
        }
    }

    /**
     * Calculates the next upcoming prayer time and builds the display list highlighting the next prayer.
     */
    private fun updateNextPrayerAndList() {
        val today = todayPrayerEntity ?: return
        val nowSeconds = System.currentTimeMillis() / 1000
        val nextInfo = PrayerCountdownHelper.getNextPrayer(today, tomorrowPrayerEntity, nowSeconds)
        _nextPrayerInfo.value = nextInfo
        _prayerList.value = PrayerCountdownHelper.getDisplayList(today, nextInfo)
    }

    /**
     * Starts a 1-second interval Coroutine timer job that decrements the remaining time
     * until the next upcoming prayer, updating the countdown LiveData smoothly.
     */
    private fun startCountdownTicker() {
        tickerJob?.cancel()
        tickerJob = viewModelScope.launch {
            while (isActive) {
                val nextInfo = _nextPrayerInfo.value
                val nowSeconds = System.currentTimeMillis() / 1000
                if (nextInfo != null) {
                    val remainingSeconds = nextInfo.targetTimestamp - nowSeconds
                    if (remainingSeconds <= 0) {
                        // Countdown reached 0; recalculate next prayer (e.g. rollover to next prayer)
                        updateNextPrayerAndList()
                    } else {
                        // Update remaining time formatted string
                        _countdownText.value = TimeUtils.formatCountdown(remainingSeconds * 1000)
                    }
                }
                delay(1000)
            }
        }
    }

    /**
     * Lifecycle callback invoked when ViewModel is destroyed.
     * Cancels the active ticker coroutine job to prevent memory leaks.
     */
    override fun onCleared() {
        super.onCleared()
        tickerJob?.cancel()
    }
}
