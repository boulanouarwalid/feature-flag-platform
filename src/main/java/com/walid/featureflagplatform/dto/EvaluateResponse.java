package com.walid.featureflagplatform.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class EvaluateResponse {
    private String key;
    private String userId;
    private String environment;
    private boolean enabled;
}
