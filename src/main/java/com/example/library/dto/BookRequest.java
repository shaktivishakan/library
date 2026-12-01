package com.example.library.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

// Data the client SENDS when creating/updating a book.
// Links to an EXISTING author by ID; it never creates one.
// Validation rules are checked by @Valid in the controller BEFORE the service runs.
public record BookRequest(

        // Required text → @NotBlank (rejects null, "", and "   ").
        // Max 200 matches the DB column (Book.title).
        @NotBlank(message = "Title is required")
        @Size(max = 200, message = "Title must be at most 200 characters")
        String title,

        // Required, max 20 → matches @Column(length = 20) on Book.isbn.
        // Uniqueness is NOT checked here: that needs the database,
        // so the service does it (existsByIsbn).
        @NotBlank(message = "ISBN is required")
        @Size(max = 20, message = "ISBN must be at most 20 characters")
        String isbn,

        // Optional: no @NotNull, so a missing year is allowed (null passes).
        // If a value IS sent, it must be > 0.
        @Positive(message = "Published year must be positive")
        Integer publishedYear,

        // Required: every book must have an author.
        // It's a Long, not a String → @NotNull (@NotBlank only works on text).
        // Whether this author actually EXISTS is checked in the service
        // (findAuthorOrThrow), because that needs a database lookup.
        @NotNull(message = "Author ID is required")
        Long authorId
) {}