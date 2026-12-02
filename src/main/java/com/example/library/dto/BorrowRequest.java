package com.example.library.dto;

import jakarta.validation.constraints.NotNull;

// What the client sends to borrow a book: just WHO and WHAT.
// No dates: the server decides borrowedOn (today) and dueDate (today + 14).
// Letting the client send dates would let them pick any due date they like.
public record BorrowRequest(

        @NotNull(message = "Member ID is required")
        Long memberId,

        @NotNull(message = "Book ID is required")
        Long bookId
) {}