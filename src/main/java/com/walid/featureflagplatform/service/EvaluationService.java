package com.walid.featureflagplatform.service;

import com.walid.featureflagplatform.dto.EvaluateResponse;
import com.walid.featureflagplatform.entity.Feature;
import com.walid.featureflagplatform.evaluator.ContextProvider;
import com.walid.featureflagplatform.evaluator.EvaluationContext;
import com.walid.featureflagplatform.evaluator.EvaluationEngine;
import com.walid.featureflagplatform.exception.FeatureNotFoundException;
import com.walid.featureflagplatform.repository.FeatureRepository;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

@Service
public class EvaluationService {

    private final FeatureRepository featureRepository;
    private final EvaluationEngine evaluationEngine;
    private final ContextProvider contextProvider;

    public EvaluationService(FeatureRepository featureRepository,
                             EvaluationEngine evaluationEngine,
                             ContextProvider contextProvider) {
        this.featureRepository = featureRepository;
        this.evaluationEngine = evaluationEngine;
        this.contextProvider = contextProvider;
    }

    @Cacheable(value = "evaluation", key = "#featureKey + ':' + #userId + ':' + #environment")
    public EvaluateResponse evaluate(String featureKey, String userId, String environment) {
        Feature feature = featureRepository.findByKey(featureKey)
                .orElseThrow(() -> new FeatureNotFoundException(featureKey));

        boolean enabled = feature.isEnabled();
        if (enabled && feature.getStrategies() != null && !feature.getStrategies().isEmpty()) {
            EvaluationContext context = contextProvider.provide(userId, environment, featureKey);
            enabled = evaluationEngine.evaluate(feature.getStrategies(), context);
        }

        return new EvaluateResponse(featureKey, userId, environment, enabled);
    }
}
