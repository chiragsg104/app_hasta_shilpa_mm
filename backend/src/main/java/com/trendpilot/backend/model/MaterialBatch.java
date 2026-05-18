package com.trendpilot.backend.model;

import java.time.Instant;

public record MaterialBatch(
        Long id,
        String productName,
        int bambooPoles,
        int caneBundles,
        double materialCost,
        double hoursWorked,
        Instant createdAt
) {
}
