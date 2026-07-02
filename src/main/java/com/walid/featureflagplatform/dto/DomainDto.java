package com.walid.featureflagplatform.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class DomainDto {
    private Long id;
    private String name;
    private String description;
}
