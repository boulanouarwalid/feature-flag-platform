package com.walid.featureflagplatform.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class StrategyDto {
    private Long id;
    private String type;
    private String config;
    private boolean active;
    private String featureKey;
}
