package com.library.exception;

/** Maps to HTTP 404. */
public class ResourceNotFoundException extends LibraryException {

    public ResourceNotFoundException(String resource, Object id) {
        super(resource + " not found: " + id);
    }
}
