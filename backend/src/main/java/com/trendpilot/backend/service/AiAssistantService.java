package com.trendpilot.backend.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.trendpilot.backend.model.AssistantRequest;
import com.trendpilot.backend.model.AssistantResponse;
import com.trendpilot.backend.model.Trend;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class AiAssistantService {
    private final TrendService trendService;
    private final ObjectMapper objectMapper;
    private final HttpClient httpClient;
    private final String apiKey;
    private final String baseUrl;
    private final String model;

    public AiAssistantService(
            TrendService trendService,
            ObjectMapper objectMapper,
            @Value("${ai.api-key}") String apiKey,
            @Value("${ai.base-url}") String baseUrl,
            @Value("${ai.model}") String model
    ) {
        this.trendService = trendService;
        this.objectMapper = objectMapper;
        this.apiKey = apiKey;
        this.baseUrl = baseUrl;
        this.model = model;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
    }

    public AssistantResponse answer(AssistantRequest request) {
        List<Trend> related = trendService.matchTrends(request.message(), request.interests());

        if (apiKey == null || apiKey.isBlank()) {
            return new AssistantResponse(localAnswer(request, related), related, "local-trend-engine", Instant.now());
        }

        try {
            return new AssistantResponse(remoteAnswer(request, related), related, model, Instant.now());
        } catch (Exception ex) {
            return new AssistantResponse(localAnswer(request, related), related, "local-fallback: " + ex.getClass().getSimpleName(), Instant.now());
        }
    }

    private String remoteAnswer(AssistantRequest request, List<Trend> related) throws Exception {
        String trendContext = objectMapper.writeValueAsString(related);
        String userInterests = objectMapper.writeValueAsString(request.interests() == null ? List.of() : request.interests());

        String systemPrompt = """
                You are Hasta-Shilpa, a practical assistant for bamboo, cane, and simple-wood artisans in India.
                Always respond with ALL of the following sections using clear headings:
                1) Product idea — what to build and who buys it.
                2) Materials — bullet list with typical quantities and what each is for.
                3) Making cost — show how you estimate material Rs, labor hours × hourly Rs, and total making cost.
                4) Selling price & profit — suggest a selling price using a stated margin % on making cost, and give expected profit per piece.
                5) Blueprint notes — step-by-step assembly/measurements (no external images).
                Keep numbers realistic for small workshops; use Rs. Use the trend context only when helpful.
                """;

        String userPrompt =
                "User question: " + request.message()
                        + "\nUser interests: " + userInterests
                        + "\nKnown trend context (JSON): " + trendContext;

        // Gemini (Generative Language API) support (optional).
        // Configure:
        // - ai.base-url=https://generativelanguage.googleapis.com/v1beta/models
        // - ai.model=gemini-1.5-flash (for example)
        // - OPENAI_API_KEY should contain the Gemini API key.
        if (baseUrl.toLowerCase().contains("generativelanguage.googleapis.com")) {
            String fullText = systemPrompt + "\n\n" + userPrompt;
            Map<String, Object> payload = Map.of(
                    "contents", List.of(
                            Map.of("parts", List.of(Map.of("text", fullText)))
                    ),
                    "generationConfig", Map.of(
                            "temperature", 0.4
                    )
            );

            String url = baseUrl + "/" + model + ":generateContent?key=" + apiKey;
            HttpRequest httpRequest = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .timeout(Duration.ofSeconds(30))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(objectMapper.writeValueAsString(payload)))
                    .build();

            HttpResponse<String> response = httpClient.send(httpRequest, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                throw new IllegalStateException("AI provider returned HTTP " + response.statusCode());
            }
            JsonNode root = objectMapper.readTree(response.body());
            String content = root.path("candidates").path(0).path("content").path("parts").path(0).path("text").asText("");
            if (content == null || content.isBlank()) {
                throw new IllegalStateException("AI provider returned empty content");
            }
            return content;
        }

        // Default: OpenAI-compatible chat/completions.
        Map<String, Object> payload = Map.of(
                "model", model,
                "messages", List.of(
                        Map.of("role", "system", "content", systemPrompt),
                        Map.of("role", "user", "content", userPrompt)
                ),
                "temperature", 0.4
        );

        HttpRequest httpRequest = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/chat/completions"))
                .timeout(Duration.ofSeconds(30))
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + apiKey)
                .POST(HttpRequest.BodyPublishers.ofString(objectMapper.writeValueAsString(payload)))
                .build();

        HttpResponse<String> response = httpClient.send(httpRequest, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() < 200 || response.statusCode() >= 300) {
            throw new IllegalStateException("AI provider returned HTTP " + response.statusCode());
        }

        JsonNode root = objectMapper.readTree(response.body());
        String content = root.path("choices").path(0).path("message").path("content").asText("");
        if (content == null || content.isBlank()) {
            throw new IllegalStateException("AI provider returned empty content");
        }
        return content;
    }

    private String localAnswer(AssistantRequest request, List<Trend> related) {
        if (related == null || related.isEmpty()) {
            return localAnswerWithoutTrends(request);
        }
        Trend lead = related.get(0);
        String secondary = related.size() > 1
                ? related.stream().skip(1).map(Trend::title).reduce((a, b) -> a + ", " + b).orElse("")
                : "general bamboo/cane urban furniture demand";
        return "The strongest signal for your question is " + lead.title() + ".\n"
                + lead.summary() + "\nMomentum " + lead.momentum() + "/100 (" + lead.timeframe() + "). "
                + "Next step: " + lead.opportunity()
                + "\n\nCost & pricing sketch (adjust to your shop):\n"
                + "- List materials (bamboo pole lengths, cane bundles, polish, fasteners) with local market rates.\n"
                + "- Estimate hours × your hourly wage → labor cost.\n"
                + "- Making cost = materials + labor.\n"
                + "- Selling price = making cost × (1 + margin%). Example 30% margin → profit ≈ making cost × 0.30.\n"
                + "\nAlso compare with: " + secondary + ".";
    }

    private String localAnswerWithoutTrends(AssistantRequest request) {
        String q = request.message() == null ? "" : request.message();
        return "Here is a practical estimate template for \"" + q + "\".\n\n"
                + "Making cost\n"
                + "- Materials: add pole/strip/polish/rope lines with Rs amounts.\n"
                + "- Labor: hours × hourly rate.\n"
                + "- Making cost = materials + labor.\n\n"
                + "Selling\n"
                + "- Pick margin % (example 25–40%).\n"
                + "- Suggested price = making cost × (1 + margin/100).\n"
                + "- Profit per piece ≈ suggested price − making cost.\n\n"
                + "Share dimensions and budget and I can tighten the numbers.";
    }
}
