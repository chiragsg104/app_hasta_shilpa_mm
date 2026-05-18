package com.trendpilot.backend.model;

import java.util.List;

public record CraftDashboardResponse(
        List<DesignItem> designs,
        List<MaterialBatch> materialBatches,
        List<MarketplaceListing> listings
) {
}
