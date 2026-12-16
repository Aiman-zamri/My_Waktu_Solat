package com.example.mywaktusolat.ui.settings

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.mywaktusolat.MyWaktuSolatApp
import com.example.mywaktusolat.data.db.ZoneEntity
import com.example.mywaktusolat.data.repository.Resource
import com.example.mywaktusolat.worker.DailyReminderWorker
import kotlinx.coroutines.launch

/**
 * SettingsViewModel manages UI state for zone search filtering and notification preferences.
 */
class SettingsViewModel(application: Application) : AndroidViewModel(application) {

    // App dependencies
    private val app = application as MyWaktuSolatApp
    private val repository = app.repository
    private val pref = app.preferencesManager

    // Complete list of all Malaysian zones
    private val allZones = mutableListOf<ZoneEntity>()

    // LiveData for zones filtered by user search text
    private val _filteredZones = MutableLiveData<List<ZoneEntity>>()
    val filteredZones: LiveData<List<ZoneEntity>> = _filteredZones

    // LiveData for currently selected zone code
    private val _selectedZoneCode = MutableLiveData<String>()
    val selectedZoneCode: LiveData<String> = _selectedZoneCode

    // LiveData for daily reminder toggle switch state
    private val _reminderEnabled = MutableLiveData<Boolean>()
    val reminderEnabled: LiveData<Boolean> = _reminderEnabled

    // LiveData UI loading and error indicators
    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _errorMessage = MutableLiveData<String?>()
    val errorMessage: LiveData<String?> = _errorMessage

    init {
        _selectedZoneCode.value = pref.selectedZoneCode
        _reminderEnabled.value = pref.dailyReminderEnabled
        fetchZones()
    }

    /**
     * Fetches Malaysian zones from Repository (REST API with Room DB caching).
     */
    fun fetchZones() {
        _isLoading.value = true
        viewModelScope.launch {
            when (val resource = repository.getZones()) {
                is Resource.Success -> {
                    _isLoading.value = false
                    allZones.clear()
                    allZones.addAll(resource.data)
                    _filteredZones.value = allZones
                }
                is Resource.Error -> {
                    _isLoading.value = false
                    _errorMessage.value = resource.message
                }
                is Resource.Loading -> {
                    _isLoading.value = true
                }
            }
        }
    }

    /**
     * Filters zones by query string matching code (e.g. TRG01), state, or district name.
     */
    fun filterZones(query: String) {
        if (query.isBlank()) {
            _filteredZones.value = allZones
        } else {
            val filtered = allZones.filter {
                it.jakimCode.contains(query, ignoreCase = true) ||
                        it.negeri.contains(query, ignoreCase = true) ||
                        it.daerah.contains(query, ignoreCase = true)
            }
            _filteredZones.value = filtered
        }
    }

    /**
     * Saves user selected zone to SharedPreferences.
     */
    fun selectZone(zone: ZoneEntity) {
        pref.selectedZoneCode = zone.jakimCode
        pref.selectedZoneName = zone.daerah
        pref.selectedZoneState = zone.negeri
        _selectedZoneCode.value = zone.jakimCode
    }

    /**
     * Updates notification preference in SharedPreferences and schedules or cancels WorkManager task.
     */
    fun setReminderEnabled(enabled: Boolean) {
        pref.dailyReminderEnabled = enabled
        _reminderEnabled.value = enabled
        if (enabled) {
            DailyReminderWorker.schedule(getApplication())
        } else {
            DailyReminderWorker.cancel(getApplication())
        }
    }
}
