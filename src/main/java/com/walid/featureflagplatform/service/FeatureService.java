package com.walid.featureflagplatform.service;

import com.walid.featureflagplatform.dto.CreateFeatureRequest;
import com.walid.featureflagplatform.dto.FeatureDto;
import com.walid.featureflagplatform.entity.AuditAction;
import com.walid.featureflagplatform.entity.Domain;
import com.walid.featureflagplatform.entity.Feature;
import com.walid.featureflagplatform.repository.DomainRepository;
import com.walid.featureflagplatform.repository.FeatureRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class FeatureService {

    private final FeatureRepository featureRepository;
    private final DomainRepository domainRepository;
    private final AuditService auditService;

    public FeatureService(FeatureRepository featureRepository,
                          DomainRepository domainRepository,
                          AuditService auditService) {
        this.featureRepository = featureRepository;
        this.domainRepository = domainRepository;
        this.auditService = auditService;
    }

    public FeatureDto createFeature(CreateFeatureRequest request) {
        if (featureRepository.existsByKey(request.getKey())) {
            throw new IllegalArgumentException("Feature with key '" + request.getKey() + "' already exists");
        }
        Domain domain = domainRepository.findById(request.getDomainId())
                .orElseThrow(() -> new RuntimeException("Domain not found with id: " + request.getDomainId()));
        Feature feature = new Feature();
        feature.setKey(request.getKey());
        feature.setDescription(request.getDescription());
        feature.setDomain(domain);
        feature = featureRepository.save(feature);
        auditService.audit(AuditAction.CREATE, "Feature", String.valueOf(feature.getId()), null);
        return toDto(feature);
    }

    @Transactional(readOnly = true)
    public FeatureDto getFeatureByKey(String key) {
        Feature feature = featureRepository.findByKey(key)
                .orElseThrow(() -> new RuntimeException("Feature not found with key: " + key));
        return toDto(feature);
    }

    @Transactional(readOnly = true)
    public List<FeatureDto> getAllFeatures() {
        return featureRepository.findAll().stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<FeatureDto> getFeaturesByDomain(Long domainId) {
        return featureRepository.findAll().stream()
                .filter(f -> f.getDomain().getId().equals(domainId))
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    public FeatureDto updateFeature(String key, CreateFeatureRequest request) {
        Feature feature = featureRepository.findByKey(key)
                .orElseThrow(() -> new RuntimeException("Feature not found with key: " + key));
        if (!feature.getKey().equals(request.getKey()) && featureRepository.existsByKey(request.getKey())) {
            throw new IllegalArgumentException("Feature with key '" + request.getKey() + "' already exists");
        }
        if (!feature.getDomain().getId().equals(request.getDomainId())) {
            Domain domain = domainRepository.findById(request.getDomainId())
                    .orElseThrow(() -> new RuntimeException("Domain not found with id: " + request.getDomainId()));
            feature.setDomain(domain);
        }
        feature.setKey(request.getKey());
        feature.setDescription(request.getDescription());
        feature = featureRepository.save(feature);
        auditService.audit(AuditAction.UPDATE, "Feature", String.valueOf(feature.getId()), null);
        return toDto(feature);
    }

    public FeatureDto toggleFeatureEnabled(String key, boolean enabled) {
        Feature feature = featureRepository.findByKey(key)
                .orElseThrow(() -> new RuntimeException("Feature not found with key: " + key));
        feature.setEnabled(enabled);
        feature = featureRepository.save(feature);
        auditService.audit(AuditAction.UPDATE, "Feature", String.valueOf(feature.getId()), null);
        return toDto(feature);
    }

    public void deleteFeature(String key) {
        Feature feature = featureRepository.findByKey(key)
                .orElseThrow(() -> new RuntimeException("Feature not found with key: " + key));
        featureRepository.delete(feature);
        auditService.audit(AuditAction.DELETE, "Feature", String.valueOf(feature.getId()), null);
    }

    private FeatureDto toDto(Feature feature) {
        return new FeatureDto(
                feature.getId(),
                feature.getKey(),
                feature.getDescription(),
                feature.isEnabled(),
                feature.getCreatedAt(),
                feature.getDomain().getId(),
                feature.getDomain().getName()
        );
    }
}
