package com.walid.featureflagplatform.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class FeatureRequest {
    @NotBlank
    private String key;
    private String description;
    @NotNull
    private Long domainId;
}
