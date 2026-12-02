package com.example.library.dto;

import java.time.LocalDateTime;

// Data the server RETURNS for a member
public record MemberResponse(
        Long id,
        String name,
        String email,
        String phone,
        LocalDateTime createdAt
) {}