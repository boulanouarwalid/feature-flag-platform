package com.walid.featureflagplatform.service;

import com.walid.featureflagplatform.annotation.Action;
import com.walid.featureflagplatform.annotation.AuditLogAnnotation;
import com.walid.featureflagplatform.annotation.EntityType;
import com.walid.featureflagplatform.dto.StrategyRequest;
import com.walid.featureflagplatform.dto.StrategyDto;
import com.walid.featureflagplatform.entity.Feature;
import com.walid.featureflagplatform.entity.Strategy;
import com.walid.featureflagplatform.entity.StrategyType;
import com.walid.featureflagplatform.exception.FeatureNotFoundException;
import com.walid.featureflagplatform.exception.InvalidStrategyTypeException;
import com.walid.featureflagplatform.exception.StrategyNotFoundException;
import com.walid.featureflagplatform.repository.FeatureRepository;
import com.walid.featureflagplatform.repository.StrategyRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class StrategyService {

    private final StrategyRepository strategyRepository;
    private final FeatureRepository featureRepository;

    @AuditLogAnnotation(action = Action.CREATE, entityType = EntityType.STRATEGY)
    @CacheEvict(value = "evaluation", allEntries = true)
    public StrategyDto addStrategy(String featureKey, StrategyRequest request) {
        Feature feature = featureRepository.findByKey(featureKey)
                .orElseThrow(() -> new FeatureNotFoundException(featureKey));
        StrategyType type;
        try {
            type = StrategyType.valueOf(request.getType().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new InvalidStrategyTypeException(request.getType());
        }
        Strategy strategy = new Strategy();
        strategy.setType(type);
        strategy.setConfig(request.getConfig());
        strategy.setFeature(feature);
        strategy = strategyRepository.save(strategy);
        return toDto(strategy);
    }

    @AuditLogAnnotation(action = Action.DELETE, entityType = EntityType.STRATEGY)
    @CacheEvict(value = "evaluation", allEntries = true)
    public void deleteStrategy(Long strategyId) {
        Strategy strategy = strategyRepository.findById(strategyId)
                .orElseThrow(() -> new StrategyNotFoundException(strategyId));
        strategyRepository.delete(strategy);
    }

    @Transactional(readOnly = true)
    public List<StrategyDto> getStrategiesForFeature(String featureKey) {
        return strategyRepository.findByFeatureKey(featureKey).stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    private StrategyDto toDto(Strategy strategy) {
        return new StrategyDto(
                strategy.getId(),
                strategy.getType().name(),
                strategy.getConfig(),
                strategy.isActive(),
                strategy.getFeature().getKey()
        );
    }
}
