package com.example.library.controller;

import com.example.library.dto.BookRequest;
import com.example.library.dto.BookResponse;
import com.example.library.dto.PageResponse;
import com.example.library.service.BookService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


import java.util.List;

// REST controller: return values are written as JSON (by Jackson)
@RestController
// Base URL for every endpoint in this class
@RequestMapping("/api/books")
public class BookController {

    private final BookService bookService;

    // Constructor injection
    public BookController(BookService bookService) {
        this.bookService = bookService;
    }

    // POST /api/books → 201 Created
    // The JSON body (with authorId) becomes a BookRequest.
    // The service checks the ISBN, looks up the author, and saves.
    @PostMapping
    public ResponseEntity<BookResponse> createBook(@Valid @RequestBody BookRequest request) {
        BookResponse response = bookService.createBook(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // GET /api/books/{id} → 200 OK
    @GetMapping("/{id}")
    public ResponseEntity<BookResponse> getBookById(@PathVariable Long id) {
        return ResponseEntity.ok(bookService.getBookById(id));
    }

    // GET /api/books?page=0&size=10&sort=title,asc
    // Spring builds the Pageable automatically from the query parameters.
    // @PageableDefault: used when the client doesn't send them,
    // so plain GET /api/books → page 0, 10 books, sorted by title.
        @GetMapping
        public ResponseEntity<PageResponse<BookResponse>> getAllBooks(
                @PageableDefault(size = 10, sort = "title") Pageable pageable)
        {
            return ResponseEntity.ok(bookService.getAllBooks(pageable));
        }

    // PUT /api/books/{id} → 200 OK
    // id from the URL = which book; body = its new data (can include a different authorId)
    @PutMapping("/{id}")
    public ResponseEntity<BookResponse> updateBook(@Valid @PathVariable Long id,
                                                   @RequestBody BookRequest request) {
        return ResponseEntity.ok(bookService.updateBook(id, request));
    }

    // DELETE /api/books/{id} → 204 No Content
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBook(@PathVariable Long id) {
        bookService.deleteBook(id);
        return ResponseEntity.noContent().build();
    }
}