package com.trendpilot.backend.model;

import jakarta.validation.constraints.NotBlank;

public record SaveAssistantDesignRequest(
        @NotBlank String title,
        @NotBlank String assistantAnalysis,
        String materialEstimate,
        String blueprintNotes,
        Double materialCost,
        Double laborCost,
        Double makingCost,
        Double suggestedSellingPrice,
        Double expectedProfit,
        String aestheticNotes
) {
}
