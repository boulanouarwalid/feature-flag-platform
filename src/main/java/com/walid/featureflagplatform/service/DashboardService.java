package com.walid.featureflagplatform.service;

import com.walid.featureflagplatform.dto.DailyCount;
import com.walid.featureflagplatform.dto.DashboardSummary;
import com.walid.featureflagplatform.repository.DomainRepository;
import com.walid.featureflagplatform.repository.FeatureRepository;
import com.walid.featureflagplatform.repository.StrategyRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class DashboardService {

    private final DomainRepository domainRepository;
    private final FeatureRepository featureRepository;
    private final StrategyRepository strategyRepository;

    public DashboardService(DomainRepository domainRepository,
                            FeatureRepository featureRepository,
                            StrategyRepository strategyRepository) {
        this.domainRepository = domainRepository;
        this.featureRepository = featureRepository;
        this.strategyRepository = strategyRepository;
    }

    public DashboardSummary getSummary() {
        long totalDomains = domainRepository.count();
        long totalFeatures = featureRepository.count();
        long enabledFeatures = featureRepository.countByEnabled(true);
        long disabledFeatures = totalFeatures - enabledFeatures;

        Map<String, Long> strategiesByType = new LinkedHashMap<>();
        List<Object[]> typeCounts = strategyRepository.countByType();
        for (Object[] row : typeCounts) {
            strategiesByType.put(((Enum<?>) row[0]).name(), ((Number) row[1]).longValue());
        }

        List<DailyCount> featuresPerDay = getFeaturesPerLast30Days();

        return new DashboardSummary(totalDomains, totalFeatures, enabledFeatures,
                disabledFeatures, strategiesByType, featuresPerDay);
    }

    private List<DailyCount> getFeaturesPerLast30Days() {
        LocalDateTime since = LocalDateTime.now().minusDays(30);
        List<Object[]> rows = featureRepository.countByDaySince(since);
        return rows.stream()
                .map(row -> new DailyCount(row[0].toString(), ((Number) row[1]).longValue()))
                .collect(Collectors.toList());
    }
}
