package com.aetherscreen.mobile.infra

import android.content.Context
import android.util.Log
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.google.firebase.remoteconfig.FirebaseRemoteConfigSettings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object RemoteConfigHelper {
    private const val TAG = "RemoteConfigHelper"

    private const val KEY_MIN_DAYS = "ads_min_days"
    private const val KEY_MIN_OPENS = "ads_min_opens"
    private const val KEY_MIN_SESSION_SECONDS = "ads_min_session_seconds"
    private const val KEY_COOLDOWN_SECONDS = "ads_cooldown_seconds"
    private const val KEY_MAX_PER_SESSION = "ads_max_per_session"
    private const val KEY_LATEST_VERSION = "latest_version"

    private val _isReadyFlow = MutableStateFlow(false)
    val isReadyFlow: StateFlow<Boolean> = _isReadyFlow.asStateFlow()

    private val remoteConfig: FirebaseRemoteConfig by lazy {
        FirebaseRemoteConfig.getInstance()
    }

    fun initialize(context: Context) {
        try {
            val configSettings = FirebaseRemoteConfigSettings.Builder()
                .setMinimumFetchIntervalInSeconds(3600) // Fetch hourly
                .build()
            remoteConfig.setConfigSettingsAsync(configSettings)

            val defaultMap = mapOf(
                KEY_MIN_DAYS to 7L,           // Default: Don't show ads for first 7 days
                KEY_MIN_OPENS to 20L,         // Default: Don't show ads for first 20 app opens
                KEY_MIN_SESSION_SECONDS to 30L, // Default: Wait 30s in session before showing ad
                KEY_COOLDOWN_SECONDS to 300L, // Default: 5 minutes between ads
                KEY_MAX_PER_SESSION to 3L,    // Default: Max 3 ads per session
                KEY_LATEST_VERSION to "1.2.0"
            )
            remoteConfig.setDefaultsAsync(defaultMap)

            remoteConfig.fetchAndActivate()
                .addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        Log.d(TAG, "Remote Config fetched and activated successfully.")
                    } else {
                        Log.w(TAG, "Remote Config fetch failed.")
                    }
                    _isReadyFlow.value = true
                }
        } catch (e: Exception) {
            Log.w(TAG, "Firebase Remote Config initialization failed: ${e.message}")
            _isReadyFlow.value = true // Set to true even on failure so listeners continue
        }
    }

    fun getMinDays(): Int = remoteConfig.getLong(KEY_MIN_DAYS).toInt()
    fun getMinOpens(): Int = remoteConfig.getLong(KEY_MIN_OPENS).toInt()
    fun getMinSessionSeconds(): Int = remoteConfig.getLong(KEY_MIN_SESSION_SECONDS).toInt()
    fun getCooldownSeconds(): Int = remoteConfig.getLong(KEY_COOLDOWN_SECONDS).toInt()
    fun getMaxPerSession(): Int = remoteConfig.getLong(KEY_MAX_PER_SESSION).toInt()
    fun getLatestVersion(): String = remoteConfig.getString(KEY_LATEST_VERSION)
}
