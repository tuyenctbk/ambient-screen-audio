package com.aetherscreen.mobile.infra

import com.aetherscreen.core.preferences.PreferencesManager
import kotlinx.coroutines.flow.first

class AdPolicyManager(private val preferencesManager: PreferencesManager) {
    private var sessionAdCount = 0
    private val sessionStartTime = System.currentTimeMillis()

    suspend fun canShowAd(): Boolean {
        // 1. Check Install Days
        val installTime = preferencesManager.installTimeFlow.first()
        val daysSinceInstall = (System.currentTimeMillis() - installTime) / (1000 * 60 * 60 * 24)
        if (daysSinceInstall < RemoteConfigHelper.getMinDays()) return false

        // 2. Check App Open Count
        val openCount = preferencesManager.appOpenCountFlow.first()
        if (openCount < RemoteConfigHelper.getMinOpens()) return false

        // 3. Check Session Duration
        val secondsInSession = (System.currentTimeMillis() - sessionStartTime) / 1000
        if (secondsInSession < RemoteConfigHelper.getMinSessionSeconds()) return false

        // 4. Check Session Max
        if (sessionAdCount >= RemoteConfigHelper.getMaxPerSession()) return false

        // 4. Check Cooldown
        val lastShowTime = preferencesManager.lastAdShowTimeFlow.first()
        val secondsSinceLastAd = (System.currentTimeMillis() - lastShowTime) / 1000
        if (secondsSinceLastAd < RemoteConfigHelper.getCooldownSeconds()) return false

        return true
    }

    suspend fun onAdShown() {
        sessionAdCount++
        preferencesManager.updateLastAdShowTime()
    }
}
