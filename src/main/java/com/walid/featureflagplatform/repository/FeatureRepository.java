package com.walid.featureflagplatform.repository;

import com.walid.featureflagplatform.entity.Feature;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface FeatureRepository extends JpaRepository<Feature, Long> {
    Optional<Feature> findByKey(String key);
    boolean existsByKey(String key);
    long countByEnabled(boolean enabled);

    @Query(value = "SELECT CAST(created_at AS DATE) AS day_group, COUNT(*) FROM features WHERE created_at >= ?1 GROUP BY CAST(created_at AS DATE) ORDER BY day_group", nativeQuery = true)
    List<Object[]> countByDaySince(LocalDateTime since);
}
