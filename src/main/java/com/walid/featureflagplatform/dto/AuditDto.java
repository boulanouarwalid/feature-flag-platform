package com.walid.featureflagplatform.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
public class AuditDto {
    private Long id;
    private LocalDateTime timestamp;
    private String action;
    private String entityType;
    private Long entityId;
    private String performedBy;
}
