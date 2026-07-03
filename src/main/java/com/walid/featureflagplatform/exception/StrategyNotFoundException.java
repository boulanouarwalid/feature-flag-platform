package com.walid.featureflagplatform.exception;

public class StrategyNotFoundException extends RuntimeException {
    public StrategyNotFoundException(Long id) {
        super("Strategy not found with id: " + id);
    }
}
