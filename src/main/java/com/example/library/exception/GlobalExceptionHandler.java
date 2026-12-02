package com.example.library.exception;

import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.core.PropertyReferenceException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

// Applies to ALL @RestControllers: any exception escaping a controller
// is routed to the matching @ExceptionHandler method below.
@RestControllerAdvice
public class GlobalExceptionHandler {

    // Logger for this class. Used to record unexpected errors on the server side.
    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    // 404: an author/book with the given id doesn't exist (thrown by our services)
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFound(ResourceNotFoundException ex,
                                                        HttpServletRequest request) {
        return buildResponse(HttpStatus.NOT_FOUND, ex.getMessage(), request, null);
    }

    // 409: creating/updating would break a uniqueness rule (e.g. duplicate ISBN)
    @ExceptionHandler(DuplicateResourceException.class)
    public ResponseEntity<ErrorResponse> handleDuplicate(DuplicateResourceException ex,
                                                         HttpServletRequest request) {
        return buildResponse(HttpStatus.CONFLICT, ex.getMessage(), request, null);
    }

    // 400: @Valid failed on a request DTO.
    // Collects EVERY failed field into a map: { "title": "Title is required", ... }
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException ex,
                                                          HttpServletRequest request) {
        // LinkedHashMap keeps fields in the order the errors were reported
        Map<String, String> fieldErrors = new LinkedHashMap<>();
        for (FieldError fieldError : ex.getBindingResult().getFieldErrors()) {
            // putIfAbsent: if one field fails two rules, keep only the first message
            // (a plain put would overwrite; a stream with toMap would throw on duplicates)
            fieldErrors.putIfAbsent(fieldError.getField(), fieldError.getDefaultMessage());
        }
        return buildResponse(HttpStatus.BAD_REQUEST, "Validation failed", request, fieldErrors);
    }

    // 400: the JSON body couldn't be read at all.
    // e.g. broken JSON syntax, or "publishedYear": "abc" (text where a number is expected).
    // This happens BEFORE validation: Jackson fails while building the DTO.
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleUnreadableBody(HttpMessageNotReadableException ex,
                                                              HttpServletRequest request) {
        return buildResponse(HttpStatus.BAD_REQUEST,
                "Request body is missing or malformed", request, null);
    }

    // 400: a URL value has the wrong type, e.g. GET /api/books/abc
    // ("abc" can't be converted to the Long that @PathVariable expects)
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponse> handleTypeMismatch(MethodArgumentTypeMismatchException ex,
                                                            HttpServletRequest request) {
        String message = "Invalid value '" + ex.getValue() + "' for parameter '" + ex.getName() + "'";
        return buildResponse(HttpStatus.BAD_REQUEST, message, request, null);
    }

    // 500: SAFETY NET for anything unexpected (bugs, DB down, ...).
    // Most general type → only used when no more specific handler matches.
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleUnexpected(Exception ex,
                                                          HttpServletRequest request) {
        // Log the FULL error (with stack trace) on the server, where developers can see it...
        log.error("Unexpected error on {} {}", request.getMethod(), request.getRequestURI(), ex);
        // ...but send the client only a generic message: internal details
        // (SQL, class names, stack traces) must never leak out of the API.
        return buildResponse(HttpStatus.INTERNAL_SERVER_ERROR,
                "An unexpected error occurred", request, null);
    }

    // 409: the request breaks a business rule given the current data
    // (e.g. deleting an author who still has books)
    @ExceptionHandler(BusinessRuleException.class)
    public ResponseEntity<ErrorResponse> handleBusinessRule(BusinessRuleException ex,
                                                            HttpServletRequest request) {
        return buildResponse(HttpStatus.CONFLICT, ex.getMessage(), request, null);
    }


    // 400: sort (or a derived query) refers to a field that doesn't exist,
    // e.g. GET /api/books?sort=banana
    @ExceptionHandler(PropertyReferenceException.class)
    public ResponseEntity<ErrorResponse> handleBadProperty(PropertyReferenceException ex,
                                                           HttpServletRequest request) {
        return buildResponse(HttpStatus.BAD_REQUEST,
                "Invalid sort field: '" + ex.getPropertyName() + "'", request, null);
    }

    // Private helper: builds the ErrorResponse + status in ONE place,
    // so every handler produces exactly the same JSON shape.
    private ResponseEntity<ErrorResponse> buildResponse(HttpStatus status,
                                                        String message,
                                                        HttpServletRequest request,
                                                        Map<String, String> errors) {
        ErrorResponse body = new ErrorResponse(
                LocalDateTime.now(),
                status.value(),                 // 404
                status.getReasonPhrase(),       // "Not Found"
                message,
                request.getRequestURI(),        // "/api/books/99"
                errors
        );
        return ResponseEntity.status(status).body(body);
    }
}