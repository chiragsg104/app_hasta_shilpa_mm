package com.trendpilot.backend.repository;

import com.trendpilot.backend.entity.MarketplaceListingEntity;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MarketplaceListingRepository extends JpaRepository<MarketplaceListingEntity, Long> {
    List<MarketplaceListingEntity> findAllByOrderByCreatedAtDesc();
}
