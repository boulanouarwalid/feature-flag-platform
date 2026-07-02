package com.walid.featureflagplatform.repository;

import com.walid.featureflagplatform.entity.Strategy;
import com.walid.featureflagplatform.entity.StrategyType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface StrategyRepository extends JpaRepository<Strategy, Long> {
    List<Strategy> findByFeatureId(Long featureId);
    List<Strategy> findByFeatureKey(String featureKey);

    @Query("SELECT s.type, COUNT(s) FROM Strategy s GROUP BY s.type")
    List<Object[]> countByType();
}
