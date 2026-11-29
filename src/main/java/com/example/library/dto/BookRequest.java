package com.example.library.dto;

// Data the client SENDS when creating/updating a book.
// Links to an EXISTING author by ID; it never creates one.
public record BookRequest(
        String title,
        String isbn,
        Integer publishedYear,   // Matches Book.publishedYear (a year, not a full date)
        Long authorId            // The AUTHOR's ID, not the book's
) {}