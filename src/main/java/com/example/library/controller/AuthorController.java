package com.example.library.controller;

import com.example.library.dto.AuthorRequest;
import com.example.library.dto.AuthorResponse;
import com.example.library.service.AuthorService;
import jakarta.validation.Valid;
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

    // Constructor injection, same as in the services
    public AuthorController(AuthorService authorService) {
        this.authorService = authorService;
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

    // GET /api/authors
    @GetMapping
    public ResponseEntity<List<AuthorResponse>> getAllAuthors() {
        return ResponseEntity.ok(authorService.getAllAuthors());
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
}