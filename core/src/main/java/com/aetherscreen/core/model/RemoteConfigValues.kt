package com.aetherscreen.core.model

/**
 * Data class representing all remote configuration parameters fetched from Firebase.
 */
data class RemoteConfigValues(
    val minDays: Int = 7,
    val minOpens: Int = 20,
    val minSessionSeconds: Int = 30,
    val cooldownSeconds: Int = 300,
    val maxPerSession: Int = 3,
    val latestVersion: String = "1.2.0",
    val criticalVersion: String = "1.0.0",
    val ratingMinCompletions: Int = 3,
    val ratingMinMinutes: Int = 60,
    val geminiApiKey: String = ""
)
