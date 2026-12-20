package com.library.exception;

public class NoCopiesAvailableException extends BusinessRuleViolationException {

    public NoCopiesAvailableException(String title) {
        super("No copies available for book: " + title);
    }
}
