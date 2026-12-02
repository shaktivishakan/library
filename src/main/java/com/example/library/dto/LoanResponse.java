package com.example.library.dto;

import java.time.LocalDate;

// What the server returns for a loan.
// Like BookResponse, it copies a few fields from the related entities
// (member name, book title) instead of nesting the entities themselves.
public record LoanResponse(
        Long id,
        Long memberId,
        String memberName,
        Long bookId,
        String bookTitle,
        LocalDate borrowedOn,
        LocalDate dueDate,
        LocalDate returnedOn,   // null while the book is still out
        boolean returned,       // calculated from returnedOn
        boolean overdue         // calculated from dueDate and today's date
) {}