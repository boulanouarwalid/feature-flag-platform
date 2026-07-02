package com.walid.featureflagplatform.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
@AllArgsConstructor
public class DashboardSummary {
    private long totalDomains;
    private long totalFeatures;
    private long enabledFeatures;
    private long disabledFeatures;
    private Map<String, Long> strategiesByType;
    private List<DailyCount> featuresPerDay;
}
