package com.example.library.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

// Data the client SENDS when creating/updating an author.
// Validation rules are checked by @Valid in the controller BEFORE the service runs.
public record AuthorRequest(

        // Required, and not just spaces. Max 100 matches the DB column (Author.name).
        // The message is what the client sees when the rule fails.
        @NotBlank(message = "Name is required")
        @Size(max = 100, message = "Name must be at most 100 characters")
        String name,

        // Optional: no @NotBlank. Size limit = default VARCHAR(255) column.
        @Size(max = 255, message = "Nationality must be at most 255 characters")
        String nationality,

        // Optional, but if given, it must be a date in the past.
        // (null passes: constraint annotations except @NotNull/@NotBlank/@NotEmpty
        //  treat null as valid, so optional fields stay optional)
        @Past(message = "Birth date must be in the past")
        LocalDate birthDate
) {}