package com.walid.featureflagplatform.service;

import com.walid.featureflagplatform.dto.AuditDto;
import com.walid.featureflagplatform.entity.AuditLog;
import com.walid.featureflagplatform.repository.AuditRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class AuditService {

    private final AuditRepository auditRepository;

    @Transactional(readOnly = true)
    public Page<AuditDto> getAuditEntries(String entityType, int page, int size) {
        PageRequest pageRequest = PageRequest.of(page, size);
        Page<AuditLog> entries;
        if (entityType != null && !entityType.isBlank()) {
            entries = auditRepository.findByEntityTypeOrderByTimestampDesc(entityType, pageRequest);
        } else {
            entries = auditRepository.findAllByOrderByTimestampDesc(pageRequest);
        }
        return entries.map(this::toDto);
    }

    private AuditDto toDto(AuditLog log) {
        return new AuditDto(
                log.getId(),
                log.getTimestamp(),
                log.getAction(),
                log.getEntityType(),
                log.getEntityId(),
                log.getPerformedBy()
        );
    }
}
