package com.walid.featureflagplatform.evaluator;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AllowlistStrategyEvaluatorTest {

    private final AllowlistStrategyEvaluator evaluator = new AllowlistStrategyEvaluator();

    @Test
    void listedUserReturnsTrue() {
        EvaluationContext ctx = new EvaluationContext("user1", "PROD", "f");
        assertTrue(evaluator.evaluate("{\"userIds\": [\"user1\", \"user2\"]}", ctx));
    }

    @Test
    void unlistedUserReturnsFalse() {
        EvaluationContext ctx = new EvaluationContext("user3", "PROD", "f");
        assertFalse(evaluator.evaluate("{\"userIds\": [\"user1\", \"user2\"]}", ctx));
    }

    @Test
    void emptyListReturnsFalse() {
        EvaluationContext ctx = new EvaluationContext("user1", "PROD", "f");
        assertFalse(evaluator.evaluate("{\"userIds\": []}", ctx));
    }

    @Test
    void missingUserIdsKeyReturnsFalse() {
        EvaluationContext ctx = new EvaluationContext("user1", "PROD", "f");
        assertFalse(evaluator.evaluate("{}", ctx));
    }

    @Test
    void malformedJsonReturnsFalse() {
        EvaluationContext ctx = new EvaluationContext("user1", "PROD", "f");
        assertFalse(evaluator.evaluate("bad json", ctx));
    }
}
