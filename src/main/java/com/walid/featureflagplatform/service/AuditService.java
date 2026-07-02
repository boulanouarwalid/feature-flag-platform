package com.walid.featureflagplatform.service;

import com.walid.featureflagplatform.dto.AuditDto;
import com.walid.featureflagplatform.entity.Audit;
import com.walid.featureflagplatform.entity.AuditAction;
import com.walid.featureflagplatform.repository.AuditRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@Transactional
public class AuditService {

    private final AuditRepository auditRepository;

    public AuditService(AuditRepository auditRepository) {
        this.auditRepository = auditRepository;
    }

    public void audit(AuditAction action, String entityType, String entityId, String who) {
        Audit entry = new Audit();
        entry.setTimestamp(LocalDateTime.now());
        entry.setAction(action);
        entry.setEntityType(entityType);
        entry.setEntityId(entityId);
        entry.setWho(who != null ? who : "system");
        auditRepository.save(entry);
    }

    @Transactional(readOnly = true)
    public Page<AuditDto> getAuditEntries(String entityType, int page, int size) {
        PageRequest pageRequest = PageRequest.of(page, size);
        Page<Audit> entries;
        if (entityType != null && !entityType.isBlank()) {
            entries = auditRepository.findByEntityTypeOrderByTimestampDesc(entityType, pageRequest);
        } else {
            entries = auditRepository.findAllByOrderByTimestampDesc(pageRequest);
        }
        return entries.map(this::toDto);
    }

    private AuditDto toDto(Audit audit) {
        return new AuditDto(
                audit.getId(),
                audit.getTimestamp(),
                audit.getAction().name(),
                audit.getEntityType(),
                audit.getEntityId(),
                audit.getWho()
        );
    }
}
