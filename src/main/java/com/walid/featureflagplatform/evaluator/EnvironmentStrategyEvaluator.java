package com.walid.featureflagplatform.evaluator;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.walid.featureflagplatform.entity.StrategyType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@Component
public class EnvironmentStrategyEvaluator implements StrategyEvaluator {

    private static final Logger log = LoggerFactory.getLogger(EnvironmentStrategyEvaluator.class);
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public boolean evaluate(String config, EvaluationContext context) {
        try {
            Map<String, Object> parsed = objectMapper.readValue(config, Map.class);
            Object environmentsObj = parsed.get("environments");
            if (environmentsObj instanceof List<?> environments) {
                return environments.contains(context.environment());
            }
            return false;
        } catch (JsonProcessingException | ClassCastException e) {
            log.warn("Failed to parse ENVIRONMENT config: {}", config, e);
            return false;
        }
    }

    @Override
    public StrategyType supportedType() {
        return StrategyType.ENVIRONMENT;
    }
}
