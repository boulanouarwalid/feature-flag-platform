package com.walid.featureflagplatform.evaluator;

import com.walid.featureflagplatform.entity.StrategyType;

public interface StrategyEvaluator {
    boolean evaluate(String config, EvaluationContext context);
    StrategyType supportedType();
}
