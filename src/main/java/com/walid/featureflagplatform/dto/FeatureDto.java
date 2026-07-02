package com.walid.featureflagplatform.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
public class FeatureDto {
    private Long id;
    private String key;
    private String description;
    private boolean enabled;
    private LocalDateTime createdAt;
    private Long domainId;
    private String domainName;
}
