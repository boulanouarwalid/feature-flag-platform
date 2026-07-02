package com.walid.featureflagplatform.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CreateDomainRequest {
    @NotBlank
    private String name;
    private String description;
}
