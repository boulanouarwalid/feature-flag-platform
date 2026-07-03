package com.walid.featureflagplatform.exception;

public class DuplicateFeatureException extends RuntimeException {
    public DuplicateFeatureException(String key) {
        super("Feature with key '" + key + "' already exists");
    }
}
