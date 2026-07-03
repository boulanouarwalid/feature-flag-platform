package com.walid.featureflagplatform.service;

import com.walid.featureflagplatform.dto.StrategyRequest;
import com.walid.featureflagplatform.dto.StrategyDto;
import com.walid.featureflagplatform.entity.AuditAction;
import com.walid.featureflagplatform.entity.Feature;
import com.walid.featureflagplatform.entity.Strategy;
import com.walid.featureflagplatform.entity.StrategyType;
import com.walid.featureflagplatform.exception.FeatureNotFoundException;
import com.walid.featureflagplatform.exception.InvalidStrategyTypeException;
import com.walid.featureflagplatform.exception.StrategyNotFoundException;
import com.walid.featureflagplatform.repository.FeatureRepository;
import com.walid.featureflagplatform.repository.StrategyRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class StrategyService {

    private final StrategyRepository strategyRepository;
    private final FeatureRepository featureRepository;
    private final AuditService auditService;

    public StrategyService(StrategyRepository strategyRepository,
                           FeatureRepository featureRepository,
                           AuditService auditService) {
        this.strategyRepository = strategyRepository;
        this.featureRepository = featureRepository;
        this.auditService = auditService;
    }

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
        auditService.audit(AuditAction.CREATE, "Strategy", String.valueOf(strategy.getId()), null);
        return toDto(strategy);
    }

    public void deleteStrategy(Long strategyId) {
        Strategy strategy = strategyRepository.findById(strategyId)
                .orElseThrow(() -> new StrategyNotFoundException(strategyId));
        strategyRepository.delete(strategy);
        auditService.audit(AuditAction.DELETE, "Strategy", String.valueOf(strategyId), null);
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
