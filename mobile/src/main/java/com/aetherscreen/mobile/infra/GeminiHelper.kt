package com.aetherscreen.mobile.infra

import android.util.Log
import com.aetherscreen.core.model.AiSleepNarrative
import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.content
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object GeminiHelper {
    private const val TAG = "GeminiHelper"
    // API Key provided by user
    private val API_KEY = com.aetherscreen.mobile.BuildConfig.GEMINI_API_KEY

    private val generativeModel = GenerativeModel(
        modelName = "gemini-1.5-flash",
        apiKey = API_KEY
    )

    suspend fun generateSleepNarrative(mediaTitle: String): AiSleepNarrative = withContext(Dispatchers.IO) {
        try {
            val prompt = """
                The user is about to sleep while listening to '$mediaTitle'. 
                Generate a calming, soothing 2-sentence sleep narrative (micro-story) in the second person.
                Also suggest a blackout intensity level from 0.0 to 1.0 (where 1.0 is pure black).
                Return the response in JSON format: {"narrative": "...", "intensity": 0.9}
            """.trimIndent()

            val response = generativeModel.generateContent(prompt)
            val text = response.text ?: throw Exception("Empty response from AI")
            
            // Robust JSON parsing
            val cleanJson = if (text.contains("{") && text.contains("}")) {
                text.substring(text.indexOf("{"), text.lastIndexOf("}") + 1)
            } else {
                text
            }
            
            val json = org.json.JSONObject(cleanJson)
            val narrative = json.optString("narrative", "The day is fading into a quiet night. Let your mind rest.")
            val intensity = json.optDouble("intensity", 0.9).toFloat()

            AiSleepNarrative(
                narrative = narrative,
                suggestedDimLevel = intensity,
                isSuccess = true
            )
        } catch (e: Exception) {
            Log.e(TAG, "Gemini generation failed: ${e.message}")
            AiSleepNarrative(
                narrative = "The day is fading into a quiet night. Let your mind rest as the shadows grow long and peaceful.",
                suggestedDimLevel = 0.95f,
                isSuccess = false
            )
        }
    }
}
