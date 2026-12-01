package com.example.library.exception;

// Thrown when a request is valid in shape but breaks a business rule
// given the current state of the data
// (e.g. deleting an author who still has books, borrowing a book that's already out).
// Mapped to 409 Conflict in GlobalExceptionHandler.
public class BusinessRuleException extends RuntimeException {

    public BusinessRuleException(String message) {
        super(message);
    }
}