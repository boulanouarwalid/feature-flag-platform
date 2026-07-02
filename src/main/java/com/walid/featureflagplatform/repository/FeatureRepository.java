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

    @Query("SELECT CAST(f.createdAt AS LocalDate) AS day, COUNT(f) FROM Feature f WHERE f.createdAt >= ?1 GROUP BY CAST(f.createdAt AS LocalDate) ORDER BY day")
    List<Object[]> countByDaySince(LocalDateTime since);
}
