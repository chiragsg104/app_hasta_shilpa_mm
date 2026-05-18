package com.trendpilot.backend.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;

public record FurniturePromptRequest(
        @NotBlank String prompt,
        @PositiveOrZero double localMaterialBudget,
        @PositiveOrZero double hourlyRate,
        @PositiveOrZero double profitMarginPercent
) {
}
