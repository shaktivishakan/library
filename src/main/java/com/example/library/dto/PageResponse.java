package com.example.library.dto;

import org.springframework.data.domain.Page;

import java.util.List;

// Our own, stable JSON shape for any paginated result.
// Generic <T>: the same record works for books, authors, members, ...
public record PageResponse<T>(
        List<T> content,        // the items on this page
        int page,               // current page number (0-based)
        int size,               // requested page size
        long totalElements,     // total items across ALL pages
        int totalPages,         // how many pages exist
        boolean last            // is this the final page? (handy for "Load more" buttons)
) {
    // Static factory: converts Spring's Page into our DTO.
    // Usage: PageResponse.from(page)
    public static <T> PageResponse<T> from(Page<T> page) {
        return new PageResponse<>(
                page.getContent(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.isLast()
        );
    }
}