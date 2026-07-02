package com.walid.featureflagplatform.evaluator;

import org.springframework.stereotype.Component;

@Component
public class DefaultContextProvider implements ContextProvider {

    @Override
    public EvaluationContext provide(String userId, String environment, String featureKey) {
        return new EvaluationContext(userId, environment, featureKey);
    }
}
