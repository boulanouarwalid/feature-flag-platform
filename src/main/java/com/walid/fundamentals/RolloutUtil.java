package com.walid.fundamentals;

/**
 * Utility class for deterministic percentage rollouts.
 *
 * <p>The rollout is stable because it hashes the combination of
 * userId and featureKey. The same user and feature always produce
 * the same bucket (0-99), so repeated evaluations return the same
 * result. Including the feature key ensures rollouts are independent
 * across different features.
 */
public final class RolloutUtil {

    private RolloutUtil() {
        throw new AssertionError("Utility class");
    }

    /**
     * Determines whether a user belongs to a percentage rollout.
     *
     * @param userId user identifier
     * @param featureKey feature identifier
     * @param percentage rollout percentage (0-100)
     * @return true if the user belongs to the rollout
     */
    public static boolean isInRollout(String userId,
                                      String featureKey,
                                      int percentage) {

        if (userId == null || featureKey == null) {
            return false;
        }

        if (percentage <= 0) {
            return false;
        }

        if (percentage >= 100) {
            return true;
        }
        String key = userId + ":" + featureKey;
        int bucket = Math.floorMod(key.hashCode(), 100);
        return bucket < percentage;
    }
}