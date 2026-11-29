package com.example.library.dto;

import java.time.LocalDate;

// Data the client SENDS when creating/updating an author.
// No id or createdAt: the server generates those, so the client must not control them.
public record AuthorRequest(
        String name,
        String nationality,
        LocalDate birthDate
) {}