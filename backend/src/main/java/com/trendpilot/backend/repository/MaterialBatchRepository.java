package com.trendpilot.backend.repository;

import com.trendpilot.backend.entity.MaterialBatchEntity;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MaterialBatchRepository extends JpaRepository<MaterialBatchEntity, Long> {
    List<MaterialBatchEntity> findAllByOrderByCreatedAtDesc();
}
