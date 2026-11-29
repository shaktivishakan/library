package com.example.library.dto;

import java.time.LocalDateTime;

// Data the server RETURNS for a book.
// authorId + authorName are copied from book.getAuthor(), so the response
// contains author DATA, not an Author object (this prevents JSON recursion).
public record BookResponse(
        Long id,
        String title,
        String isbn,
        Integer publishedYear,
        Long authorId,
        String authorName,
        LocalDateTime createdAt
) {}