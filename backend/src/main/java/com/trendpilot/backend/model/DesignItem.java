package com.trendpilot.backend.model;

public record DesignItem(
        String id,
        String title,
        String category,
        String description,
        String dimensions,
        String difficulty,
        int trendScore,
        String blueprintNotes,
        String imageUrl,
        String blueprintUrl
) {
}
