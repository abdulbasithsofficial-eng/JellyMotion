package com.example.data.api

import android.util.Log
import com.example.BuildConfig
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

// --- Gemini Request / Response models using pre-configured Moshi ---

@JsonClass(generateAdapter = true)
data class Part(
    @Json(name = "text") val text: String? = null
)

@JsonClass(generateAdapter = true)
data class Content(
    @Json(name = "parts") val parts: List<Part>
)

@JsonClass(generateAdapter = true)
data class GenerateContentRequest(
    @Json(name = "contents") val contents: List<Content>
)

@JsonClass(generateAdapter = true)
data class Candidate(
    @Json(name = "content") val content: Content
)

@JsonClass(generateAdapter = true)
data class GenerateContentResponse(
    @Json(name = "candidates") val candidates: List<Candidate>?
)

// --- Retrofit API Interface ---
interface GeminiApiService {
    @POST("v1beta/models/gemini-3.5-flash:generateContent")
    suspend fun generateContent(
        @Query("key") apiKey: String,
        @Body request: GenerateContentRequest
    ): GenerateContentResponse
}

// --- Singleton Client Wrapper ---
object GeminiClient {
    private const val BASE_URL = "https://generativelanguage.googleapis.com/"

    private val moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    val service: GeminiApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(GeminiApiService::class.java)
    }
}

// --- API Service Wrapper ---
class GeminiManager {

    private val tag = "GeminiManager"

    // Resolves API key: handles placeholder defaults safely
    private fun getApiKey(): String {
        val rawKey = BuildConfig.GEMINI_API_KEY
        return if (rawKey.isEmpty() || rawKey == "MY_GEMINI_API_KEY" || rawKey.contains("placeholder", ignoreCase = true)) {
            ""
        } else {
            rawKey
        }
    }

    /**
     * Checks if a valid API key is available. If empty or dummy, we provide graceful mock fallbacks
     * so that the app stays 100% crash-free even without runtime keys.
     */
    fun isKeyAvailable(): Boolean {
        return getApiKey().isNotEmpty()
    }

    suspend fun generateCreativeResponse(prompt: String, fallbackText: String): String = withContext(Dispatchers.IO) {
        val key = getApiKey()
        if (key.isEmpty()) {
            Log.w(tag, "Gemini API key is not configured. Falling back to default generation.")
            delaySimulatedNetwork()
            return@withContext fallbackText
        }

        val request = GenerateContentRequest(
            contents = listOf(Content(parts = listOf(Part(text = prompt))))
        )

        try {
            val response = GeminiClient.service.generateContent(key, request)
            val text = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
            text?.trim() ?: "Empty recommendation."
        } catch (e: Exception) {
            Log.e(tag, "Exception during Gemini generation", e)
            "AI Assistant (Error offline: ${e.localizedMessage})\n\nFallback Setup:\n$fallbackText"
        }
    }

    private suspend fun delaySimulatedNetwork() {
        kotlinx.coroutines.delay(1200) // Simulated aesthetic delay
    }

    // AI-driven Smart Auto-Enhance Suggestions
    suspend fun getAiEnhanceSuggestions(mediaType: String, concept: String): String {
        val prompt = """
            You are a master digital editor like a professional colorist at Adobe Lightroom and CapCut.
            The user is editing a $mediaType with the theme/concept: "$concept".
            Provide a short, extremely aesthetic 3-step recommendation list on what color grading, filter, HSL adjustments, and speed/focus settings would make it pop.
            Make it highly professional, precise (giving numeric slider suggestions like Exposure +10, Contrast +5, Saturation -15), and visually evocative. Keep the response to 4 concise bullet points under 70 words total.
        """.trimIndent()

        val sampleFallback = """
            ✨ Lumina AI Tone Analysis [Teal & Orange Grade]:
            • Exposure: Increase slightly to +12 to lift midtones.
            • HSL Orange & Yellow: Push saturation up +15 to make highlights warm; decrease blues to -10 for contrast.
            • Vignette: Add -8 overlay to center viewer focus.
            • Sharpness: Maximize slider at +25 to reveal structural highlights.
        """.trimIndent()

        return generateCreativeResponse(prompt, sampleFallback)
    }

    // AI social media caption generator
    suspend fun generateCaptionsForMedia(concept: String): String {
        val prompt = """
            The user is exporting an edited project in Lumina Creator with theme: "$concept".
            Generate 3 premium, highly engaging alternative social media captions (one artistic, one punchy, one quote/cinematic format) along with 5 top trending editing hashtags (like #capcut, #lightroom, #cinematic, #aestheticedits).
            Format cleanly and beautifully. Max 100 words.
        """.trimIndent()

        val sampleFallback = """
            🎬 Option 1 (Cinematic):
            "Chasing light in the quiet hours. Every frame is a story told in silence. 🌓✨"

            ⚡ Option 2 (Punchy):
            "Graded to absolute perfection in Lumina. Standard remains premium. 🚀"

            🌹 Option 3 (Minimalist):
            "Captured mid-thought. 🎨📽️"

            🏷️ Hashtags:
            #LuminaEditor #CinematicLight #LightroomVibe #CreativeEditing #AestheticRolls #ColorGrading
        """.trimIndent()

        return generateCreativeResponse(prompt, sampleFallback)
    }

    // AI Anime Converter instructions generator
    suspend fun generateAnimePrompt(concept: String): String {
        val prompt = """
            The user wants to convert their photo with concept "$concept" into high-fidelity Japanese Anime style (Studio Ghibli / Makoto Shinkai style).
            Provide a beautiful, highly detailed visual prompt/recipe of what features should be warped, saturated, or outlined.
            Format beautifully in 3 sentences. Max 60 words.
        """.trimIndent()

        val sampleFallback = """
            🌸 Ghibli-Cinematics Seed Recipe:
            Convert light profiles to soft ambient pastel watercolor glazes. Enhance dramatic radial sky illumination with towering layered cumulus clouds. Warp outlines with charcoal pencil contours, boosting viridian greens and sky-blues by +45% for a nostalgic summer dreamscape.
        """.trimIndent()

        return generateCreativeResponse(prompt, sampleFallback)
    }
}
