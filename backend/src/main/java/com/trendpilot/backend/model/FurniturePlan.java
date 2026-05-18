package com.trendpilot.backend.model;

import java.time.Instant;

public record FurniturePlan(
        Long id,
        String title,
        String trendReason,
        String materialRequirement,
        String blueprint,
        String blueprintDownloadUrl,
        double materialCost,
        double laborCost,
        double makingCost,
        double suggestedSellingPrice,
        double expectedProfit,
        String traditionalAestheticNotes,
        boolean aiGenerated,
        Instant createdAt
) {
}
