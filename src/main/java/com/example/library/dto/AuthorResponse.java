package com.example.library.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

// Data the server RETURNS for an author.
// Includes server-generated fields (id, createdAt) the client didn't send.
public record AuthorResponse(
        Long id,
        String name, String nationality, LocalDate birthDate,
        LocalDateTime createdAt
) {}