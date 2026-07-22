package com.aetherscreen.mobile.infra

import android.content.Context
import android.util.Log
import com.aetherscreen.core.model.RemoteConfigValues
import com.aetherscreen.core.preferences.PreferencesManager
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.google.firebase.remoteconfig.FirebaseRemoteConfigSettings
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

object RemoteConfigHelper {
    private const val TAG = "RemoteConfigHelper"

    private const val KEY_MIN_DAYS = "ads_min_days"
    private const val KEY_MIN_OPENS = "ads_min_opens"
    private const val KEY_MIN_SESSION_SECONDS = "ads_min_session_seconds"
    private const val KEY_COOLDOWN_SECONDS = "ads_cooldown_seconds"
    private const val KEY_MAX_PER_SESSION = "ads_max_per_session"
    private const val KEY_LATEST_VERSION = "latest_version"
    private const val KEY_CRITICAL_VERSION = "critical_version"
    private const val KEY_RATING_MIN_COMPLETIONS = "rating_min_completions"
    private const val KEY_RATING_MIN_MINUTES = "rating_min_minutes"
    private const val KEY_GEMINI_API_KEY = "gemini_api_key"

    private val _isReadyFlow = MutableStateFlow(false)
    val isReadyFlow: StateFlow<Boolean> = _isReadyFlow.asStateFlow()

    private val _configFlow = MutableStateFlow(RemoteConfigValues())
    val configFlow: StateFlow<RemoteConfigValues> = _configFlow.asStateFlow()

    private val remoteConfig: FirebaseRemoteConfig by lazy {
        FirebaseRemoteConfig.getInstance()
    }

    private var preferencesManager: PreferencesManager? = null

    fun initialize(context: Context) {
        val prefs = PreferencesManager(context)
        preferencesManager = prefs

        // Immediately load from local cache (LKG)
        CoroutineScope(Dispatchers.Main).launch {
            prefs.rcCacheFlow.collectLatest { cachedValues ->
                _configFlow.value = cachedValues
            }
        }

        try {
            val configSettings = FirebaseRemoteConfigSettings.Builder()
                .setMinimumFetchIntervalInSeconds(3600)
                .build()
            remoteConfig.setConfigSettingsAsync(configSettings)

            val defaults = RemoteConfigValues()
            val defaultMap = mapOf(
                KEY_MIN_DAYS to defaults.minDays.toLong(),
                KEY_MIN_OPENS to defaults.minOpens.toLong(),
                KEY_MIN_SESSION_SECONDS to defaults.minSessionSeconds.toLong(),
                KEY_COOLDOWN_SECONDS to defaults.cooldownSeconds.toLong(),
                KEY_MAX_PER_SESSION to defaults.maxPerSession.toLong(),
                KEY_LATEST_VERSION to defaults.latestVersion,
                KEY_CRITICAL_VERSION to defaults.criticalVersion,
                KEY_RATING_MIN_COMPLETIONS to defaults.ratingMinCompletions.toLong(),
                KEY_RATING_MIN_MINUTES to defaults.ratingMinMinutes.toLong(),
                KEY_GEMINI_API_KEY to defaults.geminiApiKey
            )
            remoteConfig.setDefaultsAsync(defaultMap)

            remoteConfig.fetchAndActivate()
                .addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        Log.d(TAG, "Remote Config fetched and activated successfully.")
                        val newValues = RemoteConfigValues(
                            minDays = remoteConfig.getLong(KEY_MIN_DAYS).toInt(),
                            minOpens = remoteConfig.getLong(KEY_MIN_OPENS).toInt(),
                            minSessionSeconds = remoteConfig.getLong(KEY_MIN_SESSION_SECONDS).toInt(),
                            cooldownSeconds = remoteConfig.getLong(KEY_COOLDOWN_SECONDS).toInt(),
                            maxPerSession = remoteConfig.getLong(KEY_MAX_PER_SESSION).toInt(),
                            latestVersion = remoteConfig.getString(KEY_LATEST_VERSION),
                            criticalVersion = remoteConfig.getString(KEY_CRITICAL_VERSION),
                            ratingMinCompletions = remoteConfig.getLong(KEY_RATING_MIN_COMPLETIONS).toInt(),
                            ratingMinMinutes = remoteConfig.getLong(KEY_RATING_MIN_MINUTES).toInt(),
                            geminiApiKey = remoteConfig.getString(KEY_GEMINI_API_KEY)
                        )
                        _configFlow.value = newValues
                        
                        CoroutineScope(Dispatchers.IO).launch {
                            prefs.saveRemoteConfig(newValues)
                        }
                    } else {
                        Log.w(TAG, "Remote Config fetch failed. Using LKG values.")
                    }
                    _isReadyFlow.value = true
                }
        } catch (e: Exception) {
            Log.w(TAG, "Firebase Remote Config initialization failed: ${e.message}")
            _isReadyFlow.value = true
        }
    }

    // Deprecated static getters, suggest using configFlow instead
    fun getMinDays(): Int = configFlow.value.minDays
    fun getMinOpens(): Int = configFlow.value.minOpens
    fun getMinSessionSeconds(): Int = configFlow.value.minSessionSeconds
    fun getCooldownSeconds(): Int = configFlow.value.cooldownSeconds
    fun getMaxPerSession(): Int = configFlow.value.maxPerSession
    fun getLatestVersion(): String = configFlow.value.latestVersion
}
