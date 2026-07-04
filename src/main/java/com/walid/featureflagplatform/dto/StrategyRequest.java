package com.walid.featureflagplatform.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class StrategyRequest {
    @NotBlank
    private String type;
    @NotBlank
    private String config;
}
