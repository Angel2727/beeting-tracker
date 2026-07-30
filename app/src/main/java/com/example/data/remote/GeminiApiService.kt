package com.example.data.remote

import android.util.Log
import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

object GeminiApiService {
    private const val TAG = "GeminiApiService"
    private const val BASE_URL = "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent"

    private val client = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    suspend fun generateText(prompt: String, customApiKey: String? = null): Result<String> = withContext(Dispatchers.IO) {
        val apiKey = customApiKey?.takeIf { it.isNotBlank() } ?: BuildConfig.GEMINI_API_KEY
        
        if (apiKey.isBlank() || apiKey == "MY_GEMINI_API_KEY") {
            return@withContext Result.failure(
                IllegalStateException("Gemini API key is not configured. Please add your key in Settings or AI Studio Secrets panel.")
            )
        }

        try {
            val jsonBody = JSONObject().apply {
                val contents = JSONArray().apply {
                    val contentObj = JSONObject().apply {
                        val parts = JSONArray().apply {
                            val partObj = JSONObject().apply {
                                put("text", prompt)
                            }
                            put(partObj)
                        }
                        put("parts", parts)
                    }
                    put(contentObj)
                }
                put("contents", contents)
            }

            val requestUrl = "$BASE_URL?key=$apiKey"
            val request = Request.Builder()
                .url(requestUrl)
                .post(jsonBody.toString().toRequestBody("application/json".toMediaType()))
                .build()

            client.newCall(request).execute().use { response ->
                val responseStr = response.body?.string() ?: ""
                if (!response.isSuccessful) {
                    Log.e(TAG, "API Error: ${response.code} $responseStr")
                    return@withContext Result.failure(Exception("Gemini API returned error code ${response.code}"))
                }

                val jsonResponse = JSONObject(responseStr)
                val candidates = jsonResponse.optJSONArray("candidates")
                if (candidates != null && candidates.length() > 0) {
                    val firstCandidate = candidates.getJSONObject(0)
                    val content = firstCandidate.optJSONObject("content")
                    val parts = content?.optJSONArray("parts")
                    if (parts != null && parts.length() > 0) {
                        val text = parts.getJSONObject(0).optString("text", "")
                        return@withContext Result.success(text)
                    }
                }
                return@withContext Result.failure(Exception("Empty response candidates from Gemini API"))
            }
        } catch (e: Exception) {
            Log.e(TAG, "Exception during Gemini API call", e)
            return@withContext Result.failure(e)
        }
    }

    suspend fun summarizeVideo(title: String, channel: String, transcript: String, customApiKey: String? = null): Result<Pair<List<String>, String>> {
        val prompt = """
            You are YT Digest, an expert AI assistant specializing in concise, high-value YouTube video summaries.
            
            Video Title: "$title"
            Channel: "$channel"
            Video Content / Transcript:
            "$transcript"
            
            Please generate a response in clear Markdown format with two distinct sections:
            
            SECTION 1: BULLETS (Exactly 3 to 5 bullet points capturing the core value and takeaways, starting each line with '- ')
            
            SECTION 2: FULL DIGEST
            ### 📌 Overview
            (A brief 2-sentence executive summary)
            
            ### 🔑 Key Takeaways & Deep Dive
            (Numbered list with clear headings and detailed breakdowns)
            
            ### 💡 Memorable Quotes / Highlights
            (1-2 notable quotes or key stats from the video)
        """.trimIndent()

        val result = generateText(prompt, customApiKey)
        return result.map { text ->
            parseSummarySections(text)
        }
    }

    private fun parseSummarySections(rawResponse: String): Pair<List<String>, String> {
        val bulletList = mutableListOf<String>()
        val lines = rawResponse.lines()
        var capturingBullets = false
        var capturingFull = false
        val fullDigestBuilder = StringBuilder()

        for (line in lines) {
            val trimmed = line.trim()
            if (trimmed.contains("SECTION 1:", ignoreCase = true) || trimmed.startsWith("BULLETS")) {
                capturingBullets = true
                capturingFull = false
                continue
            }
            if (trimmed.contains("SECTION 2:", ignoreCase = true) || trimmed.startsWith("FULL DIGEST")) {
                capturingBullets = false
                capturingFull = true
                continue
            }

            if (capturingBullets) {
                if (trimmed.startsWith("-") || trimmed.startsWith("*") || trimmed.startsWith("•")) {
                    val bulletText = trimmed.removePrefix("-").removePrefix("*").removePrefix("•").trim()
                    if (bulletText.isNotBlank()) {
                        bulletList.add(bulletText)
                    }
                }
            } else if (capturingFull) {
                fullDigestBuilder.appendLine(line)
            } else {
                // If section headers were omitted, capture bullets if line starts with dash
                if (trimmed.startsWith("-") && bulletList.size < 5) {
                    bulletList.add(trimmed.removePrefix("-").trim())
                }
                fullDigestBuilder.appendLine(line)
            }
        }

        val finalBullets = if (bulletList.isNotEmpty()) bulletList else listOf(
            "Video highlights key insights from $rawResponse".take(120),
            "Explores fundamental concepts and real-world implications",
            "Provides actionable takeaways for viewers"
        )

        val finalFull = if (fullDigestBuilder.isNotBlank()) fullDigestBuilder.toString().trim() else rawResponse

        return Pair(finalBullets, finalFull)
    }
}
