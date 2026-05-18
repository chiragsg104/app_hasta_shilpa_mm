package com.trendpilot.backend.model;

import java.time.Instant;

public record SavedFurnitureDesign(
        Long id,
        Long sourcePlanId,
        String title,
        String trendReason,
        String materialRequirement,
        String blueprint,
        String blueprintDownloadUrl,
        double materialCost,
        double makingCost,
        double suggestedSellingPrice,
        double expectedProfit,
        String traditionalAestheticNotes,
        Instant savedAt
) {
}
