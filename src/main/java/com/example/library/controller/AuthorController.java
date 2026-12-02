package com.example.library.controller;

import com.example.library.dto.AuthorRequest;
import com.example.library.dto.AuthorResponse;
import com.example.library.dto.BookResponse;
import com.example.library.dto.PageResponse;
import com.example.library.service.AuthorService;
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

// @RestController = @Controller + @ResponseBody:
// return values are written to the response as JSON (by Jackson), not treated as view names.
@RestController
// Base URL for every method in this class
@RequestMapping("/api/authors")
public class AuthorController {

    private final AuthorService authorService;

    private final BookService bookService;   // NEW: this controller also serves an author's books

    public AuthorController(AuthorService authorService, BookService bookService) {
        this.authorService = authorService;
        this.bookService = bookService;
    }

    // POST /api/authors
    // @RequestBody: Jackson converts the JSON body into an AuthorRequest.
    // ResponseEntity lets us choose the status code: 201 Created for a new resource.
    @PostMapping
    public ResponseEntity<AuthorResponse> createAuthor(@Valid @RequestBody AuthorRequest request) {
        AuthorResponse response = authorService.createAuthor(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // GET /api/authors/5
    // @PathVariable: takes the {id} part of the URL and passes it as a Long.
    @GetMapping("/{id}")
    public ResponseEntity<AuthorResponse> getAuthorById(@PathVariable Long id) {
        return ResponseEntity.ok(authorService.getAuthorById(id));   // ok() = 200
    }

    // AuthorController: replaces the old getAllAuthors()
    // GET /api/authors?page=0&size=10&sort=name,asc
    // Without parameters: page 0, 10 authors, sorted by name A→Z
    @GetMapping
    public ResponseEntity<PageResponse<AuthorResponse>> getAllAuthors(
            @PageableDefault(size = 10, sort = "name") Pageable pageable) {
        return ResponseEntity.ok(authorService.getAllAuthors(pageable));
    }

    // PUT /api/authors/5
    // Needs both: the id from the URL, and the new data from the body.
    @PutMapping("/{id}")
    public ResponseEntity<AuthorResponse> updateAuthor(@Valid @PathVariable Long id,
                                                       @RequestBody AuthorRequest request) {
        return ResponseEntity.ok(authorService.updateAuthor(id, request));
    }

    // DELETE /api/authors/5
    // 204 No Content: success, and there's nothing to send back.
    // ResponseEntity<Void> because the body is empty.
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAuthor(@PathVariable Long id) {
        authorService.deleteAuthor(id);
        return ResponseEntity.noContent().build();
    }

    // GET /api/authors/{id}/books?page=0&size=10&sort=title
// Lives here because the URL is under /api/authors;
// the work is done by BookService because the result is books.
    @GetMapping("/{id}/books")
    public ResponseEntity<PageResponse<BookResponse>> getBooksByAuthor(
            @PathVariable Long id,
            @PageableDefault(size = 10, sort = "title") Pageable pageable) {
        return ResponseEntity.ok(bookService.getBooksByAuthor(id, pageable));
    }
}