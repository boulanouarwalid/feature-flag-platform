package com.walid.featureflagplatform.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class StrategyRequest {
    @NotBlank
    private String type;
    @NotBlank
    private String config;
}
