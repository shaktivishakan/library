package com.example.library.exception;

// Thrown when a requested resource (author, book, ...) doesn't exist.
// Extends RuntimeException (unchecked): callers aren't forced to catch it,
// and @Transactional rolls back automatically on unchecked exceptions.
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}