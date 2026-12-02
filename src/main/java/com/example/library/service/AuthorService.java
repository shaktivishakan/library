package com.example.library.service;

import com.example.library.dto.AuthorRequest;
import com.example.library.dto.AuthorResponse;
import com.example.library.dto.PageResponse;
import com.example.library.exception.BusinessRuleException;
import com.example.library.exception.ResourceNotFoundException;
import com.example.library.mapper.AuthorMapper;
import com.example.library.model.Author;
import com.example.library.repository.AuthorRepository;
import com.example.library.repository.BookRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service   // Spring bean holding the business logic for authors
public class AuthorService {

    // final: assigned once in the constructor, never changed
    private final AuthorRepository authorRepository;
    private final AuthorMapper authorMapper;
    private final BookRepository bookRepository;

    // Constructor injection: Spring sees the only constructor and passes in
    // the repository and mapper beans automatically (no @Autowired needed)
    public AuthorService(AuthorRepository authorRepository,
                         BookRepository bookRepository,
                         AuthorMapper authorMapper) {
        this.authorRepository = authorRepository;
        this.bookRepository = bookRepository;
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

    // AuthorService: replaces the old getAllAuthors()
    @Transactional(readOnly = true)
    public PageResponse<AuthorResponse> getAllAuthors(Pageable pageable) {
        // Paged SELECT on authors + a COUNT query (inherited from JpaRepository)
        Page<Author> authors = authorRepository.findAll(pageable);

        // Convert each Author → AuthorResponse; page info (totals etc.) is kept
        Page<AuthorResponse> responses = authors.map(authorMapper::toResponse);

        // Wrap in our own stable JSON shape
        return PageResponse.from(responses);
    }

    // PUT: update an existing author
    @Transactional
    public AuthorResponse updateAuthor(Long id, AuthorRequest request) {
        Author author = findAuthorOrThrow(id);                 // keeps real id + createdAt
        authorMapper.updateEntity(request, author);            // modifies 'author' in place
        Author savedAuthor = authorRepository.save(author);    // id present → UPDATE
        return authorMapper.toResponse(savedAuthor);
    }

    // DELETE an author (only if they have no books)
    @Transactional
    public void deleteAuthor(Long id) {
        Author author = findAuthorOrThrow(id);   // 404 if the author doesn't exist

        // Business rule: an author who still has books can't be deleted.
        // Checked here for a clear 409; the DB foreign key is the backup.
        long bookCount = bookRepository.countByAuthorId(id);
        if (bookCount > 0) {
            throw new BusinessRuleException(
                    "Cannot delete author with id " + id + ": they still have " + bookCount + " book(s). "
                            + "Delete or reassign the books first.");
        }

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