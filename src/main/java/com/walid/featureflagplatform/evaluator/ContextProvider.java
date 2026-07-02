package com.walid.featureflagplatform.evaluator;

public interface ContextProvider {
    EvaluationContext provide(String userId, String environment, String featureKey);
}
