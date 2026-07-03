package com.walid.featureflagplatform.exception;

public class InvalidStrategyTypeException extends RuntimeException {
    public InvalidStrategyTypeException(String type) {
        super("Invalid strategy type: " + type);
    }
}
