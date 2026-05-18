package com.trendpilot.backend.service;

import com.trendpilot.backend.entity.DesignEntity;
import com.trendpilot.backend.entity.MarketplaceListingEntity;
import com.trendpilot.backend.entity.MaterialBatchEntity;
import com.trendpilot.backend.model.CraftDashboardResponse;
import com.trendpilot.backend.model.CreateListingRequest;
import com.trendpilot.backend.model.CreateMaterialBatchRequest;
import com.trendpilot.backend.model.DesignItem;
import com.trendpilot.backend.model.MarketplaceListing;
import com.trendpilot.backend.model.MaterialBatch;
import com.trendpilot.backend.model.PriceSuggestionRequest;
import com.trendpilot.backend.model.PriceSuggestionResponse;
import com.trendpilot.backend.repository.DesignRepository;
import com.trendpilot.backend.repository.MarketplaceListingRepository;
import com.trendpilot.backend.repository.MaterialBatchRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class CraftService {
    private final DesignRepository designRepository;
    private final MaterialBatchRepository materialBatchRepository;
    private final MarketplaceListingRepository marketplaceListingRepository;

    public CraftService(
            DesignRepository designRepository,
            MaterialBatchRepository materialBatchRepository,
            MarketplaceListingRepository marketplaceListingRepository
    ) {
        this.designRepository = designRepository;
        this.materialBatchRepository = materialBatchRepository;
        this.marketplaceListingRepository = marketplaceListingRepository;
    }

    public CraftDashboardResponse dashboard() {
        return new CraftDashboardResponse(designs(), materialBatches(), listings());
    }

    public List<DesignItem> designs() {
        return designRepository.findAllByOrderByTrendScoreDesc().stream()
                .map(this::toDesignItem)
                .toList();
    }

    public List<MaterialBatch> materialBatches() {
        return materialBatchRepository.findAllByOrderByCreatedAtDesc().stream()
                .map(this::toMaterialBatch)
                .toList();
    }

    public MaterialBatch createMaterialBatch(CreateMaterialBatchRequest request) {
        MaterialBatchEntity entity = new MaterialBatchEntity(
                request.productName().trim(),
                request.bambooPoles(),
                request.caneBundles(),
                request.materialCost(),
                request.hoursWorked()
        );
        return toMaterialBatch(materialBatchRepository.save(entity));
    }

    public List<MarketplaceListing> listings() {
        return marketplaceListingRepository.findAllByOrderByCreatedAtDesc().stream()
                .map(this::toListing)
                .toList();
    }

    public MarketplaceListing createListing(CreateListingRequest request) {
        MarketplaceListingEntity entity = new MarketplaceListingEntity(
                request.title().trim(),
                request.description().trim(),
                request.price()
        );
        return toListing(marketplaceListingRepository.save(entity));
    }

    public void deleteListing(Long id) {
        if (!marketplaceListingRepository.existsById(id)) {
            throw new IllegalArgumentException("Listing not found: " + id);
        }
        marketplaceListingRepository.deleteById(id);
    }

    public PriceSuggestionResponse suggestPrice(PriceSuggestionRequest request) {
        double laborCost = request.hoursWorked() * request.hourlyRate();
        double baseCost = request.materialCost() + laborCost;
        double marginAmount = baseCost * (request.marginPercent() / 100.0);
        double suggestedPrice = baseCost + marginAmount;
        return new PriceSuggestionResponse(
                money(laborCost),
                money(baseCost),
                money(marginAmount),
                money(suggestedPrice)
        );
    }

    private DesignItem toDesignItem(DesignEntity entity) {
        return new DesignItem(
                entity.getId(),
                entity.getTitle(),
                entity.getCategory(),
                entity.getDescription(),
                entity.getDimensions(),
                entity.getDifficulty(),
                entity.getTrendScore(),
                entity.getBlueprintNotes(),
                entity.getImageUrl(),
                entity.getBlueprintUrl()
        );
    }

    private MaterialBatch toMaterialBatch(MaterialBatchEntity entity) {
        return new MaterialBatch(
                entity.getId(),
                entity.getProductName(),
                entity.getBambooPoles(),
                entity.getCaneBundles(),
                entity.getMaterialCost(),
                entity.getHoursWorked(),
                entity.getCreatedAt()
        );
    }

    private MarketplaceListing toListing(MarketplaceListingEntity entity) {
        return new MarketplaceListing(
                entity.getId(),
                entity.getTitle(),
                entity.getDescription(),
                entity.getPrice(),
                entity.getStatus(),
                entity.getCreatedAt()
        );
    }

    private double money(double value) {
        return BigDecimal.valueOf(value).setScale(2, RoundingMode.HALF_UP).doubleValue();
    }
}
