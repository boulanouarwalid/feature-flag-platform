package com.walid.featureflagplatform.evaluator;

import com.walid.featureflagplatform.entity.Strategy;
import com.walid.featureflagplatform.entity.StrategyType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class EvaluationEngineTest {

    private EvaluationEngine engine;
    private EvaluationContext ctx;

    @BeforeEach
    void setUp() {
        engine = new EvaluationEngine(List.of(
                new PercentageStrategyEvaluator(),
                new AllowlistStrategyEvaluator(),
                new EnvironmentStrategyEvaluator()
        ));
        ctx = new EvaluationContext("user1", "PROD", "feature-a");
    }

    @Test
    void noStrategiesReturnsTrue() {
        assertTrue(engine.evaluate(List.of(), ctx));
    }

    @Test
    void nullStrategiesReturnsTrue() {
        assertTrue(engine.evaluate(null, ctx));
    }

    @Test
    void allActiveStrategiesPassReturnTrue() {
        List<Strategy> strategies = List.of(
                strategy(StrategyType.ALLOWLIST, "{\"userIds\": [\"user1\"]}", true),
                strategy(StrategyType.ENVIRONMENT, "{\"environments\": [\"PROD\"]}", true)
        );
        assertTrue(engine.evaluate(strategies, ctx));
    }

    @Test
    void oneStrategyFailsReturnsFalse() {
        List<Strategy> strategies = List.of(
                strategy(StrategyType.ALLOWLIST, "{\"userIds\": [\"user2\"]}", true),
                strategy(StrategyType.ENVIRONMENT, "{\"environments\": [\"PROD\"]}", true)
        );
        assertFalse(engine.evaluate(strategies, ctx));
    }

    @Test
    void disabledStrategyIsSkipped() {
        List<Strategy> strategies = List.of(
                strategy(StrategyType.ALLOWLIST, "{\"userIds\": [\"user2\"]}", false),
                strategy(StrategyType.ENVIRONMENT, "{\"environments\": [\"PROD\"]}", true)
        );
        assertTrue(engine.evaluate(strategies, ctx));
    }

    @Test
    void allDisabledReturnsTrue() {
        List<Strategy> strategies = List.of(
                strategy(StrategyType.ALLOWLIST, "{\"userIds\": [\"user2\"]}", false),
                strategy(StrategyType.ENVIRONMENT, "{\"environments\": [\"DEV\"]}", false)
        );
        assertTrue(engine.evaluate(strategies, ctx));
    }

    @Test
    void malformedConfigReturnsFalse() {
        List<Strategy> strategies = List.of(
                strategy(StrategyType.PERCENTAGE, "not json", true)
        );
        assertFalse(engine.evaluate(strategies, ctx));
    }

    @Test
    void unknownStrategyTypeReturnsFalse() {
        List<Strategy> strategies = List.of(
                strategy(null, "{}", true)
        );
        assertFalse(engine.evaluate(strategies, ctx));
    }

    @Test
    void allPassWithPercentageAllowlistAndEnvironment() {
        List<Strategy> strategies = List.of(
                strategy(StrategyType.PERCENTAGE, "{\"percentage\": 100}", true),
                strategy(StrategyType.ALLOWLIST, "{\"userIds\": [\"user1\"]}", true),
                strategy(StrategyType.ENVIRONMENT, "{\"environments\": [\"PROD\"]}", true)
        );
        assertTrue(engine.evaluate(strategies, ctx));
    }

    private Strategy strategy(StrategyType type, String config, boolean active) {
        Strategy s = new Strategy();
        s.setType(type);
        s.setConfig(config);
        s.setActive(active);
        return s;
    }
}
