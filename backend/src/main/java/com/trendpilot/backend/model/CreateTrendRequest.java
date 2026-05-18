package com.trendpilot.backend.model;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record CreateTrendRequest(
        @NotBlank(message = "title is required") String title,
        @NotBlank(message = "category is required") String category,
        @NotBlank(message = "summary is required") String summary,
        @Min(0) @Max(100) int momentum,
        @NotBlank(message = "timeframe is required") String timeframe,
        @NotBlank(message = "opportunity is required") String opportunity
) {
}
