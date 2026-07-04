package com.walid.featureflagplatform.evaluator;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PercentageStrategyEvaluatorTest {

    private final PercentageStrategyEvaluator evaluator = new PercentageStrategyEvaluator();

    @Test
    void userInRolloutReturnsTrue() {
        EvaluationContext ctx = new EvaluationContext("userAlfa", "PROD", "feature-x");
        assertTrue(evaluator.evaluate("{\"percentage\": 100}", ctx));
    }

    @Test
    void userOutOfRolloutReturnsFalse() {
        EvaluationContext ctx = new EvaluationContext("userAlfa", "PROD", "feature-x");
        assertFalse(evaluator.evaluate("{\"percentage\": 0}", ctx));
    }

    @Test
    void deterministicResult() {
        EvaluationContext ctx = new EvaluationContext("userBeta", "PROD", "feature-y");
        boolean first = evaluator.evaluate("{\"percentage\": 30}", ctx);
        for (int i = 0; i < 50; i++) {
            assertEquals(first, evaluator.evaluate("{\"percentage\": 30}", ctx));
        }
    }

    @Test
    void malformedJsonReturnsFalse() {
        EvaluationContext ctx = new EvaluationContext("user1", "PROD", "f");
        assertFalse(evaluator.evaluate("not json", ctx));
    }

    @Test
    void missingPercentageKeyReturnsFalse() {
        EvaluationContext ctx = new EvaluationContext("user1", "PROD", "f");
        assertFalse(evaluator.evaluate("{}", ctx));
    }

    @Test
    void nullPercentageReturnsFalse() {
        EvaluationContext ctx = new EvaluationContext("user1", "PROD", "f");
        assertFalse(evaluator.evaluate("{\"percentage\": null}", ctx));
    }
}
