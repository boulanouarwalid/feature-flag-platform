package com.walid.featureflagplatform.evaluator;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.walid.featureflagplatform.entity.StrategyType;
import com.walid.fundamentals.RolloutUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class PercentageStrategyEvaluator implements StrategyEvaluator {

    private static final Logger log = LoggerFactory.getLogger(PercentageStrategyEvaluator.class);
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public boolean evaluate(String config, EvaluationContext context) {
        try {
            Map<String, Object> parsed = objectMapper.readValue(config, Map.class);
            Object percentageObj = parsed.get("percentage");
            if (percentageObj == null) {
                return false;
            }
            int percentage = ((Number) percentageObj).intValue();
            return RolloutUtil.isInRollout(context.userId(), context.featureKey(), percentage);
        } catch (JsonProcessingException | ClassCastException | NullPointerException e) {
            log.warn("Failed to parse PERCENTAGE config: {}", config, e);
            return false;
        }
    }

    @Override
    public StrategyType supportedType() {
        return StrategyType.PERCENTAGE;
    }
}
