package com.walid.featureflagplatform.exception;

public class FeatureNotFoundException extends RuntimeException {
    public FeatureNotFoundException(String key) {
        super("Feature with key '" + key + "' not found");
    }
}
