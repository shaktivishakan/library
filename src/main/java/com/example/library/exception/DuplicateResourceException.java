package com.example.library.exception;

// Thrown when creating/updating would duplicate a value that must be unique (e.g. ISBN)
public class DuplicateResourceException extends RuntimeException {

    public DuplicateResourceException(String message) {
        super(message);
    }
}