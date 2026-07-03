package com.walid.featureflagplatform.exception;

public class DuplicateDomainException extends RuntimeException {
    public DuplicateDomainException(String name) {
        super("Domain with name '" + name + "' already exists");
    }
}
