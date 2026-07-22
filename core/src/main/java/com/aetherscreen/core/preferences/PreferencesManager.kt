package com.aetherscreen.core.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import com.aetherscreen.core.model.AppSettings
import com.aetherscreen.core.model.RemoteConfigValues
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "aether_settings")

class PreferencesManager(private val context: Context) {

    companion object {
        private val KEY_DIM_LEVEL = floatPreferencesKey("dim_level")
        private val KEY_IS_BLACKOUT_MODE = booleanPreferencesKey("is_blackout_mode")
        private val KEY_LOCK_TOUCH = booleanPreferencesKey("lock_touch")
        private val KEY_SLEEP_TIMER_MINUTES = intPreferencesKey("sleep_timer_minutes")
        private val KEY_POCKET_MODE_ENABLED = booleanPreferencesKey("pocket_mode_enabled")
        private val KEY_SHAKE_TO_WAKE_ENABLED = booleanPreferencesKey("shake_to_wake_enabled")
        private val KEY_DOUBLE_TAP_TO_WAKE_ENABLED = booleanPreferencesKey("double_tap_to_wake_enabled")
        private val KEY_BEDSIDE_CLOCK_ENABLED = booleanPreferencesKey("bedside_clock_enabled")
        private val KEY_TARGET_APPS = stringSetPreferencesKey("target_apps")
        private val KEY_ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        private val KEY_COUNTDOWN_SECONDS = intPreferencesKey("countdown_seconds")
        private val KEY_INSTALL_TIME = longPreferencesKey("install_time")
        private val KEY_APP_OPEN_COUNT = intPreferencesKey("app_open_count")
        private val KEY_LAST_AD_SHOW_TIME = longPreferencesKey("last_ad_show_time")

        // Remote Config Cache (LKG Strategy)
        private val KEY_RC_MIN_DAYS = intPreferencesKey("rc_min_days")
        private val KEY_RC_MIN_OPENS = intPreferencesKey("rc_min_opens")
        private val KEY_RC_MIN_SESSION_SECONDS = intPreferencesKey("rc_min_session_seconds")
        private val KEY_RC_COOLDOWN_SECONDS = intPreferencesKey("rc_cooldown_seconds")
        private val KEY_RC_MAX_PER_SESSION = intPreferencesKey("rc_max_per_session")
        private val KEY_RC_LATEST_VERSION = stringPreferencesKey("rc_latest_version")
        private val KEY_RC_GEMINI_API_KEY = stringPreferencesKey("rc_gemini_api_key")

        // Offline Analytics Buffer
        private val KEY_PENDING_ANALYTICS_EVENTS = stringSetPreferencesKey("pending_analytics_events")

        // Usage Tracking for Engagement
        private val KEY_TIMER_COMPLETIONS = intPreferencesKey("timer_completions")
        private val KEY_CUMULATIVE_MINUTES = intPreferencesKey("cumulative_minutes")
        private val KEY_LAST_RATING_PROMPT_TIME = longPreferencesKey("last_rating_prompt_time")
        private val KEY_LAST_UPDATE_DISMISSED_VERSION = stringPreferencesKey("last_update_dismissed_version")
        private val KEY_AI_NARRATIVES_ENABLED = booleanPreferencesKey("ai_narratives_enabled")
        
        // Smart Engagement Trackers
        private val KEY_SETTINGS_CHANGED_COUNT = intPreferencesKey("settings_changed_count")
        private val KEY_AI_NARRATIVE_COUNT = intPreferencesKey("ai_narrative_count")
    }

    val settingsFlow: Flow<AppSettings> = context.dataStore.data
        .map { preferences ->
            AppSettings(
                dimLevel = preferences[KEY_DIM_LEVEL] ?: 0.70f,
                isBlackoutMode = preferences[KEY_IS_BLACKOUT_MODE] ?: true,
                lockTouch = preferences[KEY_LOCK_TOUCH] ?: true,
                sleepTimerMinutes = preferences[KEY_SLEEP_TIMER_MINUTES] ?: 0,
                pocketModeEnabled = preferences[KEY_POCKET_MODE_ENABLED] ?: false,
                shakeToWakeEnabled = preferences[KEY_SHAKE_TO_WAKE_ENABLED] ?: true,
                doubleTapToWakeEnabled = preferences[KEY_DOUBLE_TAP_TO_WAKE_ENABLED] ?: true,
                bedsideClockEnabled = preferences[KEY_BEDSIDE_CLOCK_ENABLED] ?: false,
                targetApps = preferences[KEY_TARGET_APPS] ?: emptySet(),
                onboardingCompleted = preferences[KEY_ONBOARDING_COMPLETED] ?: false,
                countdownSeconds = preferences[KEY_COUNTDOWN_SECONDS] ?: 15,
                aiNarrativesEnabled = preferences[KEY_AI_NARRATIVES_ENABLED] ?: false
            )
        }

    suspend fun updateDimLevel(level: Float) {
        context.dataStore.edit { preferences ->
            preferences[KEY_DIM_LEVEL] = level
        }
    }

    suspend fun updateIsBlackoutMode(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[KEY_IS_BLACKOUT_MODE] = enabled
        }
    }

    suspend fun updateLockTouch(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[KEY_LOCK_TOUCH] = enabled
        }
    }

    suspend fun updateSleepTimerMinutes(minutes: Int) {
        context.dataStore.edit { preferences ->
            preferences[KEY_SLEEP_TIMER_MINUTES] = minutes
        }
    }

    suspend fun updatePocketModeEnabled(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[KEY_POCKET_MODE_ENABLED] = enabled
        }
    }

    suspend fun updateShakeToWakeEnabled(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[KEY_SHAKE_TO_WAKE_ENABLED] = enabled
        }
    }

    suspend fun updateDoubleTapToWakeEnabled(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[KEY_DOUBLE_TAP_TO_WAKE_ENABLED] = enabled
        }
    }

    suspend fun updateBedsideClockEnabled(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[KEY_BEDSIDE_CLOCK_ENABLED] = enabled
        }
    }

    suspend fun addTargetApp(packageName: String) {
        context.dataStore.edit { preferences ->
            val current = preferences[KEY_TARGET_APPS] ?: emptySet()
            preferences[KEY_TARGET_APPS] = current + packageName
        }
    }

    suspend fun removeTargetApp(packageName: String) {
        context.dataStore.edit { preferences ->
            val current = preferences[KEY_TARGET_APPS] ?: emptySet()
            preferences[KEY_TARGET_APPS] = current - packageName
        }
    }

    suspend fun updateOnboardingCompleted(completed: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[KEY_ONBOARDING_COMPLETED] = completed
        }
    }

    suspend fun updateCountdownSeconds(seconds: Int) {
        context.dataStore.edit { preferences ->
            preferences[KEY_COUNTDOWN_SECONDS] = seconds
        }
    }

    suspend fun updateAiNarrativesEnabled(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[KEY_AI_NARRATIVES_ENABLED] = enabled
        }
    }

    suspend fun incrementAppOpenCount() {
        context.dataStore.edit { preferences ->
            val current = preferences[KEY_APP_OPEN_COUNT] ?: 0
            preferences[KEY_APP_OPEN_COUNT] = current + 1
            if (preferences[KEY_INSTALL_TIME] == null) {
                preferences[KEY_INSTALL_TIME] = System.currentTimeMillis()
            }
        }
    }

    suspend fun updateLastAdShowTime() {
        context.dataStore.edit { preferences ->
            preferences[KEY_LAST_AD_SHOW_TIME] = System.currentTimeMillis()
        }
    }

    // --- Remote Config Caching ---
    suspend fun saveRemoteConfig(values: RemoteConfigValues) {
        context.dataStore.edit { prefs ->
            prefs[KEY_RC_MIN_DAYS] = values.minDays
            prefs[KEY_RC_MIN_OPENS] = values.minOpens
            prefs[KEY_RC_MIN_SESSION_SECONDS] = values.minSessionSeconds
            prefs[KEY_RC_COOLDOWN_SECONDS] = values.cooldownSeconds
            prefs[KEY_RC_MAX_PER_SESSION] = values.maxPerSession
            prefs[KEY_RC_LATEST_VERSION] = values.latestVersion
            prefs[KEY_RC_GEMINI_API_KEY] = values.geminiApiKey
        }
    }

    val rcCacheFlow: Flow<RemoteConfigValues> = context.dataStore.data.map { prefs ->
        RemoteConfigValues(
            minDays = prefs[KEY_RC_MIN_DAYS] ?: 7,
            minOpens = prefs[KEY_RC_MIN_OPENS] ?: 20,
            minSessionSeconds = prefs[KEY_RC_MIN_SESSION_SECONDS] ?: 30,
            cooldownSeconds = prefs[KEY_RC_COOLDOWN_SECONDS] ?: 300,
            maxPerSession = prefs[KEY_RC_MAX_PER_SESSION] ?: 3,
            latestVersion = prefs[KEY_RC_LATEST_VERSION] ?: "1.2.0",
            geminiApiKey = prefs[KEY_RC_GEMINI_API_KEY] ?: ""
        )
    }

    // --- Analytics Buffering ---
    suspend fun queueAnalyticsEvent(eventJson: String) {
        context.dataStore.edit { prefs ->
            val current = prefs[KEY_PENDING_ANALYTICS_EVENTS] ?: emptySet()
            prefs[KEY_PENDING_ANALYTICS_EVENTS] = current + eventJson
        }
    }

    suspend fun clearAnalyticsEvents(events: Set<String>) {
        context.dataStore.edit { prefs ->
            val current = prefs[KEY_PENDING_ANALYTICS_EVENTS] ?: emptySet()
            prefs[KEY_PENDING_ANALYTICS_EVENTS] = current - events
        }
    }

    val pendingAnalyticsEventsFlow: Flow<Set<String>> = context.dataStore.data.map { 
        it[KEY_PENDING_ANALYTICS_EVENTS] ?: emptySet() 
    }

    val installTimeFlow: Flow<Long> = context.dataStore.data.map { it[KEY_INSTALL_TIME] ?: 0L }
    val appOpenCountFlow: Flow<Int> = context.dataStore.data.map { it[KEY_APP_OPEN_COUNT] ?: 0 }
    val lastAdShowTimeFlow: Flow<Long> = context.dataStore.data.map { it[KEY_LAST_AD_SHOW_TIME] ?: 0L }

    // --- Engagement Tracking ---
    suspend fun incrementTimerCompletions() {
        context.dataStore.edit { prefs ->
            val current = prefs[KEY_TIMER_COMPLETIONS] ?: 0
            prefs[KEY_TIMER_COMPLETIONS] = current + 1
        }
    }

    suspend fun addUsageMinutes(minutes: Int) {
        context.dataStore.edit { prefs ->
            val current = prefs[KEY_CUMULATIVE_MINUTES] ?: 0
            prefs[KEY_CUMULATIVE_MINUTES] = current + minutes
        }
    }

    suspend fun updateLastRatingPromptTime() {
        context.dataStore.edit { prefs ->
            prefs[KEY_LAST_RATING_PROMPT_TIME] = System.currentTimeMillis()
        }
    }

    suspend fun setLastUpdateDismissedVersion(version: String) {
        context.dataStore.edit { prefs ->
            prefs[KEY_LAST_UPDATE_DISMISSED_VERSION] = version
        }
    }

    val timerCompletionsFlow: Flow<Int> = context.dataStore.data.map { it[KEY_TIMER_COMPLETIONS] ?: 0 }
    val cumulativeMinutesFlow: Flow<Int> = context.dataStore.data.map { it[KEY_CUMULATIVE_MINUTES] ?: 0 }
    val lastRatingPromptTimeFlow: Flow<Long> = context.dataStore.data.map { it[KEY_LAST_RATING_PROMPT_TIME] ?: 0L }
    val lastUpdateDismissedVersionFlow: Flow<String> = context.dataStore.data.map { it[KEY_LAST_UPDATE_DISMISSED_VERSION] ?: "" }

    // --- Smart Engagement ---
    suspend fun incrementSettingsChangedCount() {
        context.dataStore.edit { prefs ->
            val current = prefs[KEY_SETTINGS_CHANGED_COUNT] ?: 0
            prefs[KEY_SETTINGS_CHANGED_COUNT] = current + 1
        }
    }

    suspend fun incrementAiNarrativeCount() {
        context.dataStore.edit { prefs ->
            val current = prefs[KEY_AI_NARRATIVE_COUNT] ?: 0
            prefs[KEY_AI_NARRATIVE_COUNT] = current + 1
        }
    }

    val settingsChangedCountFlow: Flow<Int> = context.dataStore.data.map { it[KEY_SETTINGS_CHANGED_COUNT] ?: 0 }
    val aiNarrativeCountFlow: Flow<Int> = context.dataStore.data.map { it[KEY_AI_NARRATIVE_COUNT] ?: 0 }
}
