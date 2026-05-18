package com.trendpilot.backend.repository;

import com.trendpilot.backend.entity.SavedFurnitureDesignEntity;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SavedFurnitureDesignRepository extends JpaRepository<SavedFurnitureDesignEntity, Long> {
    List<SavedFurnitureDesignEntity> findAllByOrderBySavedAtDesc();
    boolean existsBySourcePlanId(Long sourcePlanId);
}
