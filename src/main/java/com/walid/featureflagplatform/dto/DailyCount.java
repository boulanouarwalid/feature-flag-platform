package com.walid.featureflagplatform.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class DailyCount {
    private String date;
    private long count;
}
