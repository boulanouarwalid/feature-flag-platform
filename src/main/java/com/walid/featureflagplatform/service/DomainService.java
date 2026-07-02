package com.walid.featureflagplatform.service;

import com.walid.featureflagplatform.dto.CreateDomainRequest;
import com.walid.featureflagplatform.dto.DomainDto;
import com.walid.featureflagplatform.entity.AuditAction;
import com.walid.featureflagplatform.entity.Domain;
import com.walid.featureflagplatform.repository.DomainRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class DomainService {

    private final DomainRepository domainRepository;
    private final AuditService auditService;

    public DomainService(DomainRepository domainRepository, AuditService auditService) {
        this.domainRepository = domainRepository;
        this.auditService = auditService;
    }

    public DomainDto createDomain(CreateDomainRequest request) {
        if (domainRepository.existsByName(request.getName())) {
            throw new IllegalArgumentException("Domain with name '" + request.getName() + "' already exists");
        }
        Domain domain = new Domain();
        domain.setName(request.getName());
        domain.setDescription(request.getDescription());
        domain = domainRepository.save(domain);
        auditService.audit(AuditAction.CREATE, "Domain", String.valueOf(domain.getId()), null);
        return toDto(domain);
    }

    @Transactional(readOnly = true)
    public DomainDto getDomain(Long id) {
        Domain domain = domainRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Domain not found with id: " + id));
        return toDto(domain);
    }

    @Transactional(readOnly = true)
    public DomainDto getDomainByName(String name) {
        Domain domain = domainRepository.findByName(name)
                .orElseThrow(() -> new RuntimeException("Domain not found with name: " + name));
        return toDto(domain);
    }

    @Transactional(readOnly = true)
    public List<DomainDto> getAllDomains() {
        return domainRepository.findAll().stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    public DomainDto updateDomain(Long id, CreateDomainRequest request) {
        Domain domain = domainRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Domain not found with id: " + id));
        if (!domain.getName().equals(request.getName()) && domainRepository.existsByName(request.getName())) {
            throw new IllegalArgumentException("Domain with name '" + request.getName() + "' already exists");
        }
        domain.setName(request.getName());
        domain.setDescription(request.getDescription());
        domain = domainRepository.save(domain);
        auditService.audit(AuditAction.UPDATE, "Domain", String.valueOf(domain.getId()), null);
        return toDto(domain);
    }

    public void deleteDomain(Long id) {
        Domain domain = domainRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Domain not found with id: " + id));
        domainRepository.delete(domain);
        auditService.audit(AuditAction.DELETE, "Domain", String.valueOf(id), null);
    }

    private DomainDto toDto(Domain domain) {
        return new DomainDto(domain.getId(), domain.getName(), domain.getDescription());
    }
}
