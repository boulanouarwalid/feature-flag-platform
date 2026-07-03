package com.walid.featureflagplatform.exception;

public class DomainNotFoundException extends RuntimeException {
    public DomainNotFoundException(Long id) {
        super("Domain not found with id: " + id);
    }
    public DomainNotFoundException(String name) {
        super("Domain not found with name: " + name);
    }
}
