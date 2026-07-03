package com.walid.featureflagplatform.service;

import com.walid.featureflagplatform.annotation.Action;
import com.walid.featureflagplatform.annotation.AuditLogAnnotation;
import com.walid.featureflagplatform.annotation.EntityType;
import com.walid.featureflagplatform.dto.FeatureRequest;
import com.walid.featureflagplatform.dto.FeatureDto;
import com.walid.featureflagplatform.entity.Domain;
import com.walid.featureflagplatform.entity.Feature;
import com.walid.featureflagplatform.exception.DomainNotFoundException;
import com.walid.featureflagplatform.exception.DuplicateFeatureException;
import com.walid.featureflagplatform.exception.FeatureNotFoundException;
import com.walid.featureflagplatform.repository.DomainRepository;
import com.walid.featureflagplatform.repository.FeatureRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class FeatureService {

    private final FeatureRepository featureRepository;
    private final DomainRepository domainRepository;

    @AuditLogAnnotation(action = Action.CREATE, entityType = EntityType.FEATURE)
    public FeatureDto createFeature(FeatureRequest request) {
        if (featureRepository.existsByKey(request.getKey())) {
            throw new DuplicateFeatureException(request.getKey());
        }
        Domain domain = domainRepository.findById(request.getDomainId())
                .orElseThrow(() -> new DomainNotFoundException(request.getDomainId()));
        Feature feature = new Feature();
        feature.setKey(request.getKey());
        feature.setDescription(request.getDescription());
        feature.setDomain(domain);
        feature = featureRepository.save(feature);
        return toDto(feature);
    }

    @Transactional(readOnly = true)
    public FeatureDto getFeatureByKey(String key) {
        Feature feature = featureRepository.findByKey(key)
                .orElseThrow(() -> new FeatureNotFoundException(key));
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

    @AuditLogAnnotation(action = Action.UPDATE, entityType = EntityType.FEATURE)
    public FeatureDto updateFeature(String key, FeatureRequest request) {
        Feature feature = featureRepository.findByKey(key)
                .orElseThrow(() -> new FeatureNotFoundException(key));
        if (!feature.getKey().equals(request.getKey()) && featureRepository.existsByKey(request.getKey())) {
            throw new DuplicateFeatureException(request.getKey());
        }
        if (!feature.getDomain().getId().equals(request.getDomainId())) {
            Domain domain = domainRepository.findById(request.getDomainId())
                    .orElseThrow(() -> new DomainNotFoundException(request.getDomainId()));
            feature.setDomain(domain);
        }
        feature.setKey(request.getKey());
        feature.setDescription(request.getDescription());
        feature = featureRepository.save(feature);
        return toDto(feature);
    }

    @AuditLogAnnotation(action = Action.UPDATE, entityType = EntityType.FEATURE)
    @CacheEvict(value = "evaluation", allEntries = true)
    public FeatureDto toggleFeatureEnabled(String key, boolean enabled) {
        Feature feature = featureRepository.findByKey(key)
                .orElseThrow(() -> new FeatureNotFoundException(key));
        feature.setEnabled(enabled);
        feature = featureRepository.save(feature);
        return toDto(feature);
    }

    @AuditLogAnnotation(action = Action.DELETE, entityType = EntityType.FEATURE)
    @CacheEvict(value = "evaluation", allEntries = true)
    public void deleteFeature(String key) {
        Feature feature = featureRepository.findByKey(key)
                .orElseThrow(() -> new FeatureNotFoundException(key));
        featureRepository.delete(feature);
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
