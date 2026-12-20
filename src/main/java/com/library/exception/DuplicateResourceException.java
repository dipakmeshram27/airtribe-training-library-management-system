package com.library.exception;

public class DuplicateResourceException extends BusinessRuleViolationException {

    public DuplicateResourceException(String resource, String key) {
        super(resource + " already exists: " + key);
    }
}
