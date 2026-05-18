package com.trendpilot.backend.model;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record CreateListingRequest(
        @NotBlank String title,
        @NotBlank String description,
        @Min(0) double price
) {
}
