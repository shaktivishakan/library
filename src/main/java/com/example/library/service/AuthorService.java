package com.example.library.service;

import com.example.library.dto.AuthorRequest;
import com.example.library.dto.AuthorResponse;
import com.example.library.exception.ResourceNotFoundException;
import com.example.library.mapper.AuthorMapper;
import com.example.library.model.Author;
import com.example.library.repository.AuthorRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service   // Spring bean holding the business logic for authors
public class AuthorService {

    // final: assigned once in the constructor, never changed
    private final AuthorRepository authorRepository;
    private final AuthorMapper authorMapper;

    // Constructor injection: Spring sees the only constructor and passes in
    // the repository and mapper beans automatically (no @Autowired needed)
    public AuthorService(AuthorRepository authorRepository, AuthorMapper authorMapper) {
        this.authorRepository = authorRepository;
        this.authorMapper = authorMapper;
    }

    // POST: create a new author
    @Transactional
    public AuthorResponse createAuthor(AuthorRequest request) {
        Author author = authorMapper.toEntity(request);        // DTO → entity (id = null)
        Author savedAuthor = authorRepository.save(author);    // INSERT; id + createdAt now set
        return authorMapper.toResponse(savedAuthor);           // entity → response
    }

    // GET one author by id
    @Transactional(readOnly = true)
    public AuthorResponse getAuthorById(Long id) {
        return authorMapper.toResponse(findAuthorOrThrow(id));
    }

    // GET all authors
    @Transactional(readOnly = true)
    public List<AuthorResponse> getAllAuthors() {
        return authorRepository.findAll()
                .stream()
                .map(authorMapper::toResponse)   // convert each Author → AuthorResponse
                .toList();
    }

    // PUT: update an existing author
    @Transactional
    public AuthorResponse updateAuthor(Long id, AuthorRequest request) {
        Author author = findAuthorOrThrow(id);                 // keeps real id + createdAt
        authorMapper.updateEntity(request, author);            // modifies 'author' in place
        Author savedAuthor = authorRepository.save(author);    // id present → UPDATE
        return authorMapper.toResponse(savedAuthor);
    }

    // DELETE an author
    @Transactional
    public void deleteAuthor(Long id) {
        Author author = findAuthorOrThrow(id);
        authorRepository.delete(author);
    }

    // Private helper: the "load or throw" logic, written ONCE.
    // private = internal detail of this class, not part of its public API.
    // If the error message ever changes, there's one place to edit.
    private Author findAuthorOrThrow(Long id) {
        return authorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Author not found with id: " + id));
    }
}