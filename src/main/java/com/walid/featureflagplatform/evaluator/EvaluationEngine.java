package com.walid.featureflagplatform.evaluator;

import com.walid.featureflagplatform.entity.Strategy;
import com.walid.featureflagplatform.entity.StrategyType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Component
public class EvaluationEngine {

    private static final Logger log = LoggerFactory.getLogger(EvaluationEngine.class);
    private final Map<StrategyType, StrategyEvaluator> evaluators = new EnumMap<>(StrategyType.class);

    public EvaluationEngine(List<StrategyEvaluator> evaluatorList) {
        for (StrategyEvaluator evaluator : evaluatorList) {
            evaluators.put(evaluator.supportedType(), evaluator);
        }
    }

    public boolean evaluate(List<Strategy> strategies, EvaluationContext context) {
        if (strategies == null || strategies.isEmpty()) {
            return true;
        }

        for (Strategy strategy : strategies) {
            if (!strategy.isActive()) {
                continue;
            }

            StrategyEvaluator evaluator = evaluators.get(strategy.getType());
            if (evaluator == null) {
                log.warn("No evaluator found for strategy type: {}", strategy.getType());
                return false;
            }

            try {
                if (!evaluator.evaluate(strategy.getConfig(), context)) {
                    return false;
                }
            } catch (Exception e) {
                log.warn("Evaluation failed for strategy id={} type={}", strategy.getId(), strategy.getType(), e);
                return false;
            }
        }

        return true;
    }
}
