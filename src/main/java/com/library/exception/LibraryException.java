package com.library.exception;

/** Root of all domain-specific exceptions. */
public abstract class LibraryException extends RuntimeException {

    protected LibraryException(String message) {
        super(message);
    }
}
