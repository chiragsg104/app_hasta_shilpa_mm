package com.trendpilot.backend.repository;

import com.trendpilot.backend.entity.TrendEntity;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TrendRepository extends JpaRepository<TrendEntity, String> {
    List<TrendEntity> findAllByOrderByMomentumDesc();
}
