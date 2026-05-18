package com.trendpilot.backend.model;

public record Trend(
        String id,
        String title,
        String category,
        String summary,
        int momentum,
        String timeframe,
        String opportunity
) {
}
