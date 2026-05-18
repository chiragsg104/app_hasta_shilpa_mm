package com.trendpilot.backend.model;

import jakarta.validation.constraints.Min;

public record PriceSuggestionRequest(
        @Min(0) double materialCost,
        @Min(0) double hoursWorked,
        @Min(0) double hourlyRate,
        @Min(0) double marginPercent
) {
}
