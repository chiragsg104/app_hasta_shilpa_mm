package com.trendpilot.backend.model;

public record PriceSuggestionResponse(
        double laborCost,
        double baseCost,
        double marginAmount,
        double suggestedPrice
) {
}
