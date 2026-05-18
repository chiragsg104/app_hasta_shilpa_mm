package com.trendpilot.backend.model;

import java.time.Instant;
import java.util.List;

public record TrendsResponse(
        List<Trend> trends,
        Instant generatedAt
) {
}
