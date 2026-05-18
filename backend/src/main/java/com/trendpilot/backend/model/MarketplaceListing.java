package com.trendpilot.backend.model;

import java.time.Instant;

public record MarketplaceListing(
        Long id,
        String title,
        String description,
        double price,
        String status,
        Instant createdAt
) {
}
