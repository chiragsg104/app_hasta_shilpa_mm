package com.trendpilot.app.model

data class GeminiRequest(
    val contents: List<GeminiContent>,
    val generationConfig: GeminiGenerationConfig? = null
)

data class GeminiContent(
    val role: String = "user",
    val parts: List<GeminiPart>
)

data class GeminiPart(
    val text: String? = null,
    val inlineData: GeminiInlineData? = null
)

data class GeminiInlineData(
    val mimeType: String,
    val data: String // Base64 encoded string
)

data class GeminiGenerationConfig(
    val responseModalities: List<String>? = null,
    val thinkingConfig: GeminiThinkingConfig? = null
)

data class GeminiThinkingConfig(
    val thinkingLevel: String? = null
)

data class GeminiResponse(
    val candidates: List<GeminiCandidate>? = null
)

data class GeminiCandidate(
    val content: GeminiContent? = null
)
