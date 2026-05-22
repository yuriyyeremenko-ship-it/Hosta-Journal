package com.example.api

import android.util.Log
import com.example.BuildConfig
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.ResponseBody
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Query
import java.util.concurrent.TimeUnit
import org.json.JSONObject

// Request data structures matching the required Gemini REST API format
data class GeminiPart(val text: String)
data class GeminiContent(val parts: List<GeminiPart>)
data class GeminiResponseFormatText(val mimeType: String)
data class GeminiResponseFormat(val text: GeminiResponseFormatText)
data class GeminiGenerationConfig(
    val responseFormat: GeminiResponseFormat? = null,
    val temperature: Float? = null
)
data class GeminiRequest(
    val contents: List<GeminiContent>,
    val generationConfig: GeminiGenerationConfig? = null
)

interface GeminiApi {
    @POST("v1beta/models/gemini-3.5-flash:generateContent")
    suspend fun generateContent(
        @Query("key") apiKey: String,
        @Body request: GeminiRequest
    ): ResponseBody
}

data class HostaProfile(
    val cultivarName: String,
    val description: String = "",
    val size: String = "Medium", // Mini, Small, Medium, Large, Gigantic
    val color: String = "Green", // Blue, Emerald, Yellow, Green, Variegated, White-centered
    val sunTolerance: String = "Part Shade", // Full Shade, Part Shade, Sun Tolerant, Full Sun
    val slugResistance: String = "Medium", // High, Medium, Low
    val fragrant: Boolean = false,
    val leafTexture: String = "Smooth", // Smooth, Pebbled, Corrugated, Wavy
    val hybridizer: String = "",
    val growthRate: String = "Medium", // Fast, Medium, Slow
    val sportOrSeedling: String = "Cultivar", // Cultivar, Sport, Seedling
    val parentCultivarName: String = "" // Parent name for lineage
)

object GeminiClient {
    private const val TAG = "GeminiClient"
    private const val BASE_URL = "https://generativelanguage.googleapis.com/"

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    private val retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(MoshiConverterFactory.create()) // Use moshi for structure, manually parse JSON from text candidate
        .build()

    private val api: GeminiApi = retrofit.create(GeminiApi::class.java)

    suspend fun getHostaProfile(name: String): HostaProfile? {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            Log.e(TAG, "API Key is missing or default placeholder")
            return null
        }

        val systemPrompt = """
            You are an expert Hosta botanist and cataloger. Look up Hosta cultivar: "$name".
            Synthesize and extract precise botanical and taxonomic specifications for this cultivar.
            Your query MUST cross-reference and pull accurate details from the three main hosta databases:
            1. The Hosta Library (https://www.hostalibrary.org/)
            2. MyHostas (https://myhostas.be/)
            3. NH Hostas (https://nhhostas.com/)

            Provide a highly accurate short description and the exact registered or standard horticultural properties.
            Always output a valid, clean JSON object with this key structure:
            {
              "name": "$name",
              "description": "Short official botanical and history description synthesized from hostalibrary.org, myhostas.be, and nhhostas.com.",
              "size": "Mini" / "Small" / "Medium" / "Large" / "Gigantic",
              "color": "Blue" / "Emerald" / "Yellow" / "Green" / "Variegated" / "White-centered",
              "sunTolerance": "Full Shade" / "Part Shade" / "Sun Tolerant" / "Full Sun",
              "slugResistance": "High" / "Medium" / "Low",
              "fragrant": true/false,
              "leafTexture": "Smooth" / "Pebbled" / "Corrugated" / "Wavy",
              "hybridizer": "Name of the hybridizer / introducer and registration year",
              "growthRate": "Fast" / "Medium" / "Slow",
              "sportOrSeedling": "Cultivar" / "Sport" / "Seedling",
              "parentCultivarName": "The parent hosta if it is a sport or seedling (e.g. Halcyon for June)"
            }
        """.trimIndent()

        val request = GeminiRequest(
            contents = listOf(
                GeminiContent(
                    parts = listOf(GeminiPart(text = systemPrompt))
                )
            ),
            generationConfig = GeminiGenerationConfig(
                responseFormat = GeminiResponseFormat(text = GeminiResponseFormatText(mimeType = "application/json")),
                temperature = 0.2f
            )
        )

        return try {
            val responseBody = api.generateContent(apiKey, request)
            val responseText = responseBody.string()
            val jsonResponse = JSONObject(responseText)
            val candidates = jsonResponse.getJSONArray("candidates")
            val firstCandidate = candidates.getJSONObject(0)
            val content = firstCandidate.getJSONObject("content")
            val parts = content.getJSONArray("parts")
            val firstPart = parts.getJSONObject(0)
            val extractedJsonText = firstPart.getString("text")

            // Safe robust lookup clean parsing in case markdown block surrounds json
            var cleanPartText = extractedJsonText.trim()
            if (cleanPartText.startsWith("```") || !cleanPartText.startsWith("{")) {
                val jsonStartIndex = cleanPartText.indexOf("{")
                val jsonEndIndex = cleanPartText.lastIndexOf("}")
                if (jsonStartIndex != -1 && jsonEndIndex != -1 && jsonEndIndex > jsonStartIndex) {
                    cleanPartText = cleanPartText.substring(jsonStartIndex, jsonEndIndex + 1)
                }
            }

            val profileObj = JSONObject(cleanPartText)
            HostaProfile(
                cultivarName = profileObj.optString("name", name),
                description = profileObj.optString("description", ""),
                size = profileObj.optString("size", "Medium"),
                color = profileObj.optString("color", "Green"),
                sunTolerance = profileObj.optString("sunTolerance", "Part Shade"),
                slugResistance = profileObj.optString("slugResistance", "Medium"),
                fragrant = profileObj.optBoolean("fragrant", false),
                leafTexture = profileObj.optString("leafTexture", "Smooth"),
                hybridizer = profileObj.optString("hybridizer", ""),
                growthRate = profileObj.optString("growthRate", "Medium"),
                sportOrSeedling = profileObj.optString("sportOrSeedling", "Cultivar"),
                parentCultivarName = profileObj.optString("parentCultivarName", "")
            )
        } catch (e: Exception) {
            Log.e(TAG, "Error fetching hosta profile with Gemini: ", e)
            null
        }
    }
}
