package com.walid.fundamentals;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RolloutUtilTest {

    @Test
    void zeroPercentageReturnsFalse() {
        assertFalse(RolloutUtil.isInRollout("user1", "feature", 0));
    }

    @Test
    void negativePercentageReturnsFalse() {
        assertFalse(RolloutUtil.isInRollout("user1", "feature", -10));
    }

    @Test
    void hundredPercentageReturnsTrue() {
        assertTrue(RolloutUtil.isInRollout("user1", "feature", 100));
    }

    @Test
    void aboveHundredReturnsTrue() {
        assertTrue(RolloutUtil.isInRollout("user1", "feature", 200));
    }

    @Test
    void nullUserIdReturnsFalse() {
        assertFalse(RolloutUtil.isInRollout(null, "feature", 50));
    }

    @Test
    void nullFeatureKeyReturnsFalse() {
        assertFalse(RolloutUtil.isInRollout("user1", null, 50));
    }

    @Test
    void bothNullReturnsFalse() {
        assertFalse(RolloutUtil.isInRollout(null, null, 50));
    }

    @Test
    void deterministicForSameUserAndFeature() {
        boolean first = RolloutUtil.isInRollout("user1", "feature-x", 50);
        for (int i = 0; i < 100; i++) {
            assertEquals(first, RolloutUtil.isInRollout("user1", "feature-x", 50));
        }
    }

    @Test
    void independentAcrossFeatures() {
        boolean forFeatureA = RolloutUtil.isInRollout("user1", "feature-a", 50);
        boolean forFeatureB = RolloutUtil.isInRollout("user1", "feature-b", 50);
        boolean sameAfter = RolloutUtil.isInRollout("user1", "feature-a", 50);
        assertEquals(forFeatureA, sameAfter, "feature-a must be stable");
        boolean sameBAfter = RolloutUtil.isInRollout("user1", "feature-b", 50);
        assertEquals(forFeatureB, sameBAfter, "feature-b must be stable");
    }

    @Test
    void roughlyUniformDistribution() {
        int inside = 0;
        int trials = 10000;
        for (int i = 0; i < trials; i++) {
            if (RolloutUtil.isInRollout("user" + i, "feature", 25)) {
                inside++;
            }
        }
        assertTrue(inside > 2200 && inside < 2800,
                "Expected ~2500 ± 300, got " + inside);
    }

    @Test
    void zeroPercentAlwaysFalseAcrossUsers() {
        for (int i = 0; i < 1000; i++) {
            assertFalse(RolloutUtil.isInRollout("user" + i, "feature", 0));
        }
    }

    @Test
    void hundredPercentAlwaysTrueAcrossUsers() {
        for (int i = 0; i < 1000; i++) {
            assertTrue(RolloutUtil.isInRollout("user" + i, "feature", 100));
        }
    }
}
