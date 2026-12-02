package com.example.library.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// Data the client SENDS when creating/updating a member
public record MemberRequest(

        @NotBlank(message = "Name is required")
        @Size(max = 100, message = "Name must be at most 100 characters")
        String name,

        // NEW: @Email checks the FORMAT (something@something).
        // It does NOT check that the email is unique; that needs the DB → service.
        // @Email lets null through, so @NotBlank is still needed to make it required.
        @NotBlank(message = "Email is required")
        @Email(message = "Email must be a valid email address")
        @Size(max = 150, message = "Email must be at most 150 characters")
        String email,

        // Optional
        @Size(max = 20, message = "Phone must be at most 20 characters")
        String phone
) {}