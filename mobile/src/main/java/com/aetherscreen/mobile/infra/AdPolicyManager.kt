package com.aetherscreen.mobile.infra

import com.aetherscreen.core.preferences.PreferencesManager
import kotlinx.coroutines.flow.first

enum class AdProvider {
    ADMOB,
    UNITY,
    NONE
}

enum class UpdatePriority {
    NONE,
    LOW,
    HIGH
}

/**
 * Manages engagement policies including Ads, Ratings, and Update prompts.
 */
class AdPolicyManager(private val preferencesManager: PreferencesManager) {
    private var sessionAdCount = 0
    private val sessionStartTime = System.currentTimeMillis()
    
    private var currentProvider = AdProvider.ADMOB
    private var adMobFailureCount = 0
    
    private var sessionEventShown = false

    fun getCurrentProvider(): AdProvider = currentProvider

    fun notifyAdFailed(provider: AdProvider) {
        if (provider == AdProvider.ADMOB) {
            adMobFailureCount++
            if (adMobFailureCount >= 2) {
                currentProvider = AdProvider.UNITY
            }
        }
    }

    suspend fun canShowAd(): Boolean {
        if (sessionEventShown) return false
        
        val config = RemoteConfigHelper.configFlow.value

        // 1. Check Install Days (Delay offset)
        val installTime = preferencesManager.installTimeFlow.first()
        val daysSinceInstall = (System.currentTimeMillis() - installTime) / (1000 * 60 * 60 * 24)
        if (daysSinceInstall < config.minDays) return false

        // 2. Check App Open Count
        val openCount = preferencesManager.appOpenCountFlow.first()
        if (openCount < config.minOpens) return false
        
        // 3. Version Grace Period: No ads for first 3 opens after update
        // (Simple logic: if openCount is low, it might be a fresh update or fresh install)
        // For now, let's assume minOpens covers the fresh install.
        
        // 4. Check Session Duration
        val secondsInSession = (System.currentTimeMillis() - sessionStartTime) / 1000
        if (secondsInSession < config.minSessionSeconds) return false

        // 5. Check Session Max
        if (sessionAdCount >= config.maxPerSession) return false

        // 6. Check Cooldown
        val lastShowTime = preferencesManager.lastAdShowTimeFlow.first()
        val secondsSinceLastAd = (System.currentTimeMillis() - lastShowTime) / 1000
        if (secondsSinceLastAd < config.cooldownSeconds) return false

        return true
    }

    suspend fun onAdShown() {
        sessionAdCount++
        sessionEventShown = true
        preferencesManager.updateLastAdShowTime()
    }

    suspend fun notifyRatingPromptShown() {
        sessionEventShown = true
        preferencesManager.updateLastRatingPromptTime()
    }

    suspend fun notifyUpdateDismissed(version: String) {
        preferencesManager.setLastUpdateDismissedVersion(version)
    }

    /**
     * Returns true if we should prompt the user for an in-app review.
     * Based on "High satisfaction" milestones (Rank 2: Power User signals).
     */
    suspend fun shouldShowRating(): Boolean {
        if (sessionEventShown) return false

        val config = RemoteConfigHelper.configFlow.value
        
        // 1. Check usage milestones
        val completions = preferencesManager.timerCompletionsFlow.first()
        val cumulativeMinutes = preferencesManager.cumulativeMinutesFlow.first()
        
        val meetsUsageMilestone = completions >= config.ratingMinCompletions || 
                            cumulativeMinutes >= config.ratingMinMinutes
        
        if (!meetsUsageMilestone) return false

        // 2. Check engagement milestones (Confident of high stars)
        val settingsChanged = preferencesManager.settingsChangedCountFlow.first()
        val aiNarrativeCount = preferencesManager.aiNarrativeCountFlow.first()
        
        val isPowerUser = settingsChanged >= 2 || aiNarrativeCount >= 2
        if (!isPowerUser) return false

        // 3. Check cooldown (don't bug them too often)
        val lastPromptTime = preferencesManager.lastRatingPromptTimeFlow.first()
        val thirtyDaysMs = 30L * 24 * 60 * 60 * 1000
        if (System.currentTimeMillis() - lastPromptTime < thirtyDaysMs) return false

        return true
    }

    /**
     * Determines if and how we should prompt the user to update.
     */
    suspend fun getUpdatePriority(currentVersion: String): UpdatePriority {
        val config = RemoteConfigHelper.configFlow.value
        
        // 1. Check Critical Version (Mandatory Update)
        if (isVersionNewer(config.criticalVersion, currentVersion)) {
            return UpdatePriority.HIGH
        }

        // 2. Check Latest Version (Suggestion)
        if (isVersionNewer(config.latestVersion, currentVersion)) {
            val lastDismissed = preferencesManager.lastUpdateDismissedVersionFlow.first()
            if (config.latestVersion != lastDismissed) {
                return UpdatePriority.LOW
            }
        }

        return UpdatePriority.NONE
    }

    /**
     * Simple helper to compare semantic versions (e.g., "1.2.10" vs "1.2.2")
     */
    private fun isVersionNewer(latest: String, current: String): Boolean {
        val latestParts = latest.split(".").mapNotNull { it.toIntOrNull() }
        val currentParts = current.split(".").mapNotNull { it.toIntOrNull() }
        
        val maxLength = maxOf(latestParts.size, currentParts.size)
        for (i in 0 until maxLength) {
            val l = latestParts.getOrElse(i) { 0 }
            val c = currentParts.getOrElse(i) { 0 }
            if (l > c) return true
            if (l < c) return false
        }
        return false
    }
}
