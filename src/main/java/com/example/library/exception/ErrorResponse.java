package com.example.library.exception;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.LocalDateTime;
import java.util.Map;

// The JSON body returned for EVERY error, so clients always get the same shape.
// @JsonInclude(NON_NULL): fields that are null are left out of the JSON.
// So "errors" only appears for validation failures, where it's filled in.
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ErrorResponse(
        LocalDateTime timestamp,     // when the error happened
        int status,                  // HTTP status code, e.g. 404
        String error,                // standard name for that status, e.g. "Not Found"
        String message,              // human-readable explanation
        String path,                 // which URL was called, e.g. /api/books/99
        Map<String, String> errors   // field → message (validation errors only)
) {}