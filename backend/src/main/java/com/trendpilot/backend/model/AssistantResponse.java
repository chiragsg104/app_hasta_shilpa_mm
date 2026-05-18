package com.trendpilot.backend.model;

import java.time.Instant;
import java.util.List;

public record AssistantResponse(
        String answer,
        List<Trend> relatedTrends,
        String source,
        Instant generatedAt
) {
}
