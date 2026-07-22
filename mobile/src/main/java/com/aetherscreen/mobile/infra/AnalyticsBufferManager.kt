package com.aetherscreen.mobile.infra

import android.content.Context
import android.os.Bundle
import android.util.Log
import com.aetherscreen.core.preferences.PreferencesManager
import com.google.firebase.analytics.FirebaseAnalytics
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import org.json.JSONObject

/**
 * Manages analytics events with an offline buffer (LKG strategy).
 * Queues events in DataStore when offline and flushes them when possible.
 */
class AnalyticsBufferManager(private val context: Context) {
    private val firebaseAnalytics = FirebaseAnalytics.getInstance(context)
    private val preferencesManager = PreferencesManager(context)
    private val scope = CoroutineScope(Dispatchers.IO)

    fun logEvent(name: String, params: Bundle? = null) {
        val eventJson = eventToJson(name, params)
        
        // Always try to log to Firebase immediately
        try {
            firebaseAnalytics.logEvent(name, params)
            Log.d("AnalyticsBuffer", "Event logged directly: $name")
        } catch (e: Exception) {
            Log.w("AnalyticsBuffer", "Direct log failed, queueing: ${e.message}")
            scope.launch {
                preferencesManager.queueAnalyticsEvent(eventJson)
            }
        }
    }

    /**
     * Call this when network is available to flush the buffer
     */
    fun flushBuffer() {
        scope.launch {
            val pendingEvents = preferencesManager.pendingAnalyticsEventsFlow.first()
            if (pendingEvents.isEmpty()) return@launch

            Log.d("AnalyticsBuffer", "Flushing ${pendingEvents.size} pending events")
            val successEvents = mutableSetOf<String>()

            pendingEvents.forEach { eventJson ->
                try {
                    val event = jsonToEvent(eventJson)
                    if (event != null) {
                        firebaseAnalytics.logEvent(event.first, event.second)
                        successEvents.add(eventJson)
                    } else {
                        // Corrupted JSON, clear it anyway
                        successEvents.add(eventJson)
                    }
                } catch (e: Exception) {
                    Log.e("AnalyticsBuffer", "Failed to flush event: ${e.message}")
                }
            }

            if (successEvents.isNotEmpty()) {
                preferencesManager.clearAnalyticsEvents(successEvents)
            }
        }
    }

    private fun eventToJson(name: String, params: Bundle?): String {
        val json = JSONObject()
        json.put("name", name)
        val pJson = JSONObject()
        params?.let { bundle ->
            bundle.keySet().forEach { key ->
                val value = bundle.get(key)
                if (value != null) {
                    pJson.put(key, value)
                }
            }
        }
        json.put("params", pJson)
        return json.toString()
    }

    private fun jsonToEvent(jsonStr: String): Pair<String, Bundle>? {
        return try {
            val json = JSONObject(jsonStr)
            val name = json.getString("name")
            val pJson = json.optJSONObject("params") ?: JSONObject()
            val bundle = Bundle()
            pJson.keys().forEach { key ->
                val value = pJson.opt(key)
                when (value) {
                    is String -> bundle.putString(key, value)
                    is Int -> bundle.putInt(key, value)
                    is Long -> bundle.putLong(key, value)
                    is Double -> bundle.putDouble(key, value)
                    is Boolean -> bundle.putBoolean(key, value)
                }
            }
            Pair(name, bundle)
        } catch (e: Exception) {
            Log.e("AnalyticsBuffer", "JSON conversion error: ${e.message}")
            null
        }
    }
}
