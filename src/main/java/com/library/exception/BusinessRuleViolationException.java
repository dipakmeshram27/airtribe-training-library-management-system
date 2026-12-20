package com.library.exception;

/** A request was well-formed but conflicts with a business rule. Maps to HTTP 409. */
public class BusinessRuleViolationException extends LibraryException {

    public BusinessRuleViolationException(String message) {
        super(message);
    }
}
