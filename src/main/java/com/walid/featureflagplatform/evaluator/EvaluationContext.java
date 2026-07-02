package com.walid.featureflagplatform.evaluator;

public record EvaluationContext(String userId, String environment, String featureKey) {
}
