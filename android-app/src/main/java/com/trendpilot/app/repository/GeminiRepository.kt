package com.trendpilot.app.repository

import com.trendpilot.app.model.GeminiContent
import com.trendpilot.app.model.GeminiGenerationConfig
import com.trendpilot.app.model.GeminiPart
import com.trendpilot.app.model.GeminiRequest
import com.trendpilot.app.model.GeminiThinkingConfig
import com.trendpilot.app.network.GeminiApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import retrofit2.HttpException

class GeminiRepository(
    private val api: GeminiApi,
    private val apiKey: String = com.trendpilot.app.BuildConfig.GEMINI_API_KEY
) {

    suspend fun askAssistant(prompt: String): String = withContext(Dispatchers.IO) {
        val request = GeminiRequest(
            contents = listOf(
                GeminiContent(
                    role = "user",
                    parts = listOf(GeminiPart(text = prompt))
                )
            ),
            generationConfig = GeminiGenerationConfig(
                thinkingConfig = GeminiThinkingConfig(thinkingLevel = "HIGH")
            )
        )
        
        val response = api.generateContent("gemini-3-flash-preview", apiKey, request)
        response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text ?: "I'm sorry, I couldn't generate a response."
    }

    suspend fun generateTrendText(topic: String): String = withContext(Dispatchers.IO) {
        val prompt = "Analyze the furniture/decor trend: $topic. Keep it brief (2 sentences)."
        val request = GeminiRequest(
            contents = listOf(
                GeminiContent(
                    role = "user",
                    parts = listOf(GeminiPart(text = prompt))
                )
            ),
            generationConfig = GeminiGenerationConfig(
                thinkingConfig = GeminiThinkingConfig(thinkingLevel = "HIGH")
            )
        )
        
        val response = api.generateContent("gemini-3-flash-preview", apiKey, request)
        response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text ?: "A trending handcrafted decor style."
    }

    suspend fun generateBlueprintPlanText(prompt: String): String = withContext(Dispatchers.IO) {
        val p = "Create a furniture plan for: $prompt. Include Material requirement (with estimated costs), Blueprint instructions, and a brief trend reason. Format nicely with headings."
        val request = GeminiRequest(
            contents = listOf(
                GeminiContent(
                    role = "user",
                    parts = listOf(GeminiPart(text = p))
                )
            ),
            generationConfig = GeminiGenerationConfig(
                thinkingConfig = GeminiThinkingConfig(thinkingLevel = "HIGH")
            )
        )
        
        val response = api.generateContent("gemini-3-flash-preview", apiKey, request)
        response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text ?: "Unable to generate plan details."
    }

    suspend fun generateBlueprintImage(description: String): String? = withContext(Dispatchers.IO) {
        val prompt = "Generate a professional high quality product image based on this design description: $description. Minimalist, clean, and focus on the structural design. Do not include text, labels, watermarks, or people."
        val request = GeminiRequest(
            contents = listOf(
                GeminiContent(
                    role = "user",
                    parts = listOf(GeminiPart(text = prompt))
                )
            ),
            generationConfig = GeminiGenerationConfig(
                responseModalities = listOf("IMAGE")
            )
        )

        generateImageWithFallback(request)
    }

    private suspend fun generateImageWithFallback(request: GeminiRequest): String? {
        return generateImageWithRetry("gemini-2.5-flash-image", request)
    }

    private suspend fun generateImageWithRetry(model: String, request: GeminiRequest): String? {
        var lastError: HttpException? = null
        repeat(3) { attempt ->
            try {
                val response = api.generateContent(model, apiKey, request)
                val parts = response.candidates?.firstOrNull()?.content?.parts
                return parts?.find { it.inlineData != null }?.inlineData?.data
            } catch (ex: HttpException) {
                if (ex.code() != 429) throw ex
                lastError = ex
                delay((attempt + 1) * 2000L)
            }
        }
        throw IllegalStateException("Gemini image generation is still rate limited by Google (HTTP 429). Autopay can take a few minutes to unlock quota; wait briefly and try again.", lastError)
    }

    suspend fun analyzeCostAndProfit(blueprint: String): String = withContext(Dispatchers.IO) {
        val p = "Analyze the following furniture blueprint/steps: '$blueprint'. Provide a detailed breakdown of: 1) Material cost estimate 2) Labor cost estimate 3) Total making cost 4) Suggested selling price and 5) Expected profit margin percent. Keep the response concise and clearly formatted with these values."
        val request = GeminiRequest(
            contents = listOf(
                GeminiContent(
                    role = "user",
                    parts = listOf(GeminiPart(text = p))
                )
            ),
            generationConfig = GeminiGenerationConfig(
                thinkingConfig = GeminiThinkingConfig(thinkingLevel = "HIGH")
            )
        )
        
        val response = api.generateContent("gemini-3-flash-preview", apiKey, request)
        response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text ?: "Cost analysis unavailable."
    }

    suspend fun generateDailyTrends(): List<com.trendpilot.app.model.GoogleDailyTrend> = withContext(Dispatchers.IO) {
        val prompt = "List 20 highly specific, modern trending topics in handmade furniture and eco-friendly home decor. Return ONLY a comma separated list of the 20 topics. No extra text."
        val request = GeminiRequest(
            contents = listOf(
                GeminiContent(
                    role = "user",
                    parts = listOf(GeminiPart(text = prompt))
                )
            ),
            generationConfig = GeminiGenerationConfig(
                thinkingConfig = GeminiThinkingConfig(thinkingLevel = "HIGH")
            )
        )
        
        val response = api.generateContent("gemini-3-flash-preview", apiKey, request)
        val text = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text ?: ""
        
        if (text.isBlank()) return@withContext emptyList()
        
        text.split(",").mapNotNull {
            val title = it.trim().removePrefix("-").trim()
            if (title.isNotEmpty()) com.trendpilot.app.model.GoogleDailyTrend(title, null, null, false) else null
        }.take(20)
    }
}
