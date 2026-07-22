package com.aetherscreen.mobile.infra

import android.util.Log
import com.aetherscreen.core.model.AiSleepNarrative
import com.aetherscreen.core.model.MascotState
import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.content
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object GeminiHelper {
    private const val TAG = "GeminiHelper"

    private fun getGenerativeModel(): GenerativeModel {
        val remoteKey = RemoteConfigHelper.configFlow.value.geminiApiKey
        val fallbackKey = com.aetherscreen.mobile.BuildConfig.GEMINI_API_KEY
        
        val key = if (remoteKey.isNotEmpty()) remoteKey else fallbackKey
        
        return GenerativeModel(
            modelName = "gemini-1.5-flash",
            apiKey = key
        )
    }

    suspend fun generateSleepNarrative(mediaTitle: String): AiSleepNarrative = withContext(Dispatchers.IO) {
        try {
            val model = getGenerativeModel()
            val prompt = """
                You are Aether, a gentle cosmic spirit who guards mobile screens.
                The user is about to sleep while listening to '$mediaTitle'. 
                Generate a calming, soothing 2-sentence sleep narrative (micro-story) in the second person.
                Also suggest a blackout intensity level from 0.0 to 1.0 (where 1.0 is pure black).
                Select one mascot state for yourself: SLEEPY, HAPPY, or PULSING.
                Return the response in JSON format: {"narrative": "...", "intensity": 0.9, "state": "SLEEPY"}
            """.trimIndent()

            val response = model.generateContent(prompt)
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
            val stateStr = json.optString("state", "SLEEPY")
            val mascotState = try { MascotState.valueOf(stateStr) } catch(e: Exception) { MascotState.SLEEPY }

            AiSleepNarrative(
                narrative = narrative,
                suggestedDimLevel = intensity,
                isSuccess = true,
                mascotState = mascotState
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
