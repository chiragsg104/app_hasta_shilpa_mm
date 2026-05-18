package com.trendpilot.backend.repository;

import com.trendpilot.backend.entity.DesignEntity;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DesignRepository extends JpaRepository<DesignEntity, String> {
    List<DesignEntity> findAllByOrderByTrendScoreDesc();
}
