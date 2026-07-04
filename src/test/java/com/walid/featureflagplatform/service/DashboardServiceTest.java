package com.walid.featureflagplatform.service;

import com.walid.featureflagplatform.dto.DailyCount;
import com.walid.featureflagplatform.dto.DashboardSummary;
import com.walid.featureflagplatform.entity.StrategyType;
import com.walid.featureflagplatform.repository.DomainRepository;
import com.walid.featureflagplatform.repository.FeatureRepository;
import com.walid.featureflagplatform.repository.StrategyRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DashboardServiceTest {

    @Mock
    private DomainRepository domainRepository;

    @Mock
    private FeatureRepository featureRepository;

    @Mock
    private StrategyRepository strategyRepository;

    @InjectMocks
    private DashboardService dashboardService;

    @Test
    void getSummaryReturnsCorrectCounts() {
        when(domainRepository.count()).thenReturn(3L);
        when(featureRepository.count()).thenReturn(10L);
        when(featureRepository.countByEnabled(true)).thenReturn(4L);
        when(strategyRepository.countByType()).thenReturn(List.of(
                new Object[]{StrategyType.PERCENTAGE, 5L},
                new Object[]{StrategyType.ALLOWLIST, 3L}
        ));
        when(featureRepository.countByDaySince(any())).thenReturn(List.of(
                new Object[]{LocalDate.now().minusDays(2), 3L},
                new Object[]{LocalDate.now().minusDays(1), 5L}
        ));

        DashboardSummary summary = dashboardService.getSummary();

        assertEquals(3, summary.getTotalDomains());
        assertEquals(10, summary.getTotalFeatures());
        assertEquals(4, summary.getEnabledFeatures());
        assertEquals(6, summary.getDisabledFeatures());
        assertEquals(5, summary.getStrategiesByType().get("PERCENTAGE"));
        assertEquals(3, summary.getStrategiesByType().get("ALLOWLIST"));
        assertEquals(2, summary.getFeaturesPerDay().size());
    }

    @Test
    void getSummaryWithNoData() {
        when(domainRepository.count()).thenReturn(0L);
        when(featureRepository.count()).thenReturn(0L);
        when(featureRepository.countByEnabled(true)).thenReturn(0L);
        when(strategyRepository.countByType()).thenReturn(List.of());
        when(featureRepository.countByDaySince(any())).thenReturn(List.of());

        DashboardSummary summary = dashboardService.getSummary();

        assertEquals(0, summary.getTotalDomains());
        assertEquals(0, summary.getTotalFeatures());
        assertEquals(0, summary.getEnabledFeatures());
        assertEquals(0, summary.getDisabledFeatures());
        assertTrue(summary.getStrategiesByType().isEmpty());
        assertTrue(summary.getFeaturesPerDay().isEmpty());
    }

    @Test
    void getSummaryEnabledDisabledSumMatchesTotal() {
        when(domainRepository.count()).thenReturn(1L);
        when(featureRepository.count()).thenReturn(7L);
        when(featureRepository.countByEnabled(true)).thenReturn(3L);
        when(strategyRepository.countByType()).thenReturn(List.of());
        when(featureRepository.countByDaySince(any())).thenReturn(List.of());

        DashboardSummary summary = dashboardService.getSummary();

        assertEquals(7, summary.getEnabledFeatures() + summary.getDisabledFeatures());
    }
}
