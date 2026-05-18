package com.trendpilot.backend.model;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record CreateMaterialBatchRequest(
        @NotBlank String productName,
        @Min(0) int bambooPoles,
        @Min(0) int caneBundles,
        @Min(0) double materialCost,
        @Min(0) double hoursWorked
) {
}
