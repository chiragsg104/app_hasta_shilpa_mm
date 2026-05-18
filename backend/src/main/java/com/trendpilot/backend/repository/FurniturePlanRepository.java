package com.trendpilot.backend.repository;

import com.trendpilot.backend.entity.FurniturePlanEntity;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FurniturePlanRepository extends JpaRepository<FurniturePlanEntity, Long> {
    List<FurniturePlanEntity> findAllByOrderByCreatedAtDesc();
}
