package com.walid.featureflagplatform.evaluator;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EnvironmentStrategyEvaluatorTest {

    private final EnvironmentStrategyEvaluator evaluator = new EnvironmentStrategyEvaluator();

    @Test
    void matchingEnvironmentReturnsTrue() {
        EvaluationContext ctx = new EvaluationContext("user1", "PROD", "f");
        assertTrue(evaluator.evaluate("{\"environments\": [\"PROD\", \"STAGING\"]}", ctx));
    }

    @Test
    void nonMatchingEnvironmentReturnsFalse() {
        EvaluationContext ctx = new EvaluationContext("user1", "DEV", "f");
        assertFalse(evaluator.evaluate("{\"environments\": [\"PROD\", \"STAGING\"]}", ctx));
    }

    @Test
    void emptyListReturnsFalse() {
        EvaluationContext ctx = new EvaluationContext("user1", "PROD", "f");
        assertFalse(evaluator.evaluate("{\"environments\": []}", ctx));
    }

    @Test
    void missingEnvironmentsKeyReturnsFalse() {
        EvaluationContext ctx = new EvaluationContext("user1", "PROD", "f");
        assertFalse(evaluator.evaluate("{}", ctx));
    }

    @Test
    void malformedJsonReturnsFalse() {
        EvaluationContext ctx = new EvaluationContext("user1", "PROD", "f");
        assertFalse(evaluator.evaluate("{bad}", ctx));
    }
}
