package com.walid.featureflagplatform.repository;

import com.walid.featureflagplatform.entity.Audit;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AuditRepository extends JpaRepository<Audit, Long> {
    Page<Audit> findAllByOrderByTimestampDesc(Pageable pageable);
    Page<Audit> findByEntityTypeOrderByTimestampDesc(String entityType, Pageable pageable);
}
