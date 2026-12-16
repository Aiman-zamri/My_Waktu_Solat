package com.example.mywaktusolat.data.pref

import android.content.Context
import android.content.SharedPreferences

/**
 * SharedPreferences Helper class managing persistent app settings and local preferences.
 * Handles user's selected Malaysian zone and daily reminder notification toggle.
 */
class PreferencesManager(context: Context) {

    // Private SharedPreferences instance scoped to app's private storage
    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)

    /**
     * Getter and Setter for the selected JAKIM zone code (e.g. "TRG01").
     * Defaults to TRG01 (Kuala Terengganu) on first launch.
     */
    var selectedZoneCode: String
        get() = prefs.getString(KEY_ZONE_CODE, DEFAULT_ZONE_CODE) ?: DEFAULT_ZONE_CODE
        set(value) = prefs.edit().putString(KEY_ZONE_CODE, value).apply()

    /**
     * Getter and Setter for the selected zone area display name.
     */
    var selectedZoneName: String
        get() = prefs.getString(KEY_ZONE_NAME, DEFAULT_ZONE_NAME) ?: DEFAULT_ZONE_NAME
        set(value) = prefs.edit().putString(KEY_ZONE_NAME, value).apply()

    /**
     * Getter and Setter for the selected zone state/negeri name.
     */
    var selectedZoneState: String
        get() = prefs.getString(KEY_ZONE_STATE, DEFAULT_ZONE_STATE) ?: DEFAULT_ZONE_STATE
        set(value) = prefs.edit().putString(KEY_ZONE_STATE, value).apply()

    /**
     * Getter and Setter for the daily prayer reminder notification preference (Boolean).
     */
    var dailyReminderEnabled: Boolean
        get() = prefs.getBoolean(KEY_DAILY_REMINDER, true)
        set(value) = prefs.edit().putBoolean(KEY_DAILY_REMINDER, value).apply()

    companion object {
        // Shared Preference XML file name
        private const val PREF_NAME = "waktu_solat_prefs"

        // Preference keys
        private const val KEY_ZONE_CODE = "key_zone_code"
        private const val KEY_ZONE_NAME = "key_zone_name"
        private const val KEY_ZONE_STATE = "key_zone_state"
        private const val KEY_DAILY_REMINDER = "key_daily_reminder"

        // Default values for initial startup (Kuala Terengganu, TRG01)
        const val DEFAULT_ZONE_CODE = "TRG01"
        const val DEFAULT_ZONE_NAME = "Kuala Terengganu, Marang, Kuala Nerus"
        const val DEFAULT_ZONE_STATE = "Terengganu"
    }
}
