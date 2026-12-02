package com.example.library.service;

import com.example.library.dto.BookRequest;
import com.example.library.dto.BookResponse;
import com.example.library.dto.PageResponse;
import com.example.library.exception.DuplicateResourceException;
import com.example.library.exception.ResourceNotFoundException;
import com.example.library.mapper.BookMapper;
import com.example.library.model.Author;
import com.example.library.model.Book;
import com.example.library.repository.AuthorRepository;
import com.example.library.repository.BookRepository;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import org.springframework.data.domain.Pageable;
import java.util.List;

@Service   // Spring bean holding the business logic for books
public class BookService {

    private final BookRepository bookRepository;
    // Needed to turn request.authorId() into a real Author entity
    private final AuthorRepository authorRepository;
    private final BookMapper bookMapper;

    // Constructor injection: Spring passes in all three beans automatically
    public BookService(BookRepository bookRepository,
                       AuthorRepository authorRepository,
                       BookMapper bookMapper) {
        this.bookRepository = bookRepository;
        this.authorRepository = authorRepository;
        this.bookMapper = bookMapper;
    }

    // POST: create a new book linked to an EXISTING author
    @Transactional
    public BookResponse createBook(BookRequest request) {

        // Business rule 1: ISBNs must be unique.
        // Checked here for a clear error; the DB unique constraint is the backup.
        if (bookRepository.existsByIsbn(request.isbn())) {
            throw new DuplicateResourceException("A book with ISBN " + request.isbn() + " already exists");
        }

        // Business rule 2: the author must exist (needs a DB lookup → service, not mapper)
        Author author = findAuthorOrThrow(request.authorId());

        // Built here, not in the mapper, because it needs the Author entity
        Book book = new Book(request.title(), request.isbn(), request.publishedYear(), author);

        // Keep both sides of the relationship in sync in memory.
        // (book.author is already set by the constructor; this also adds the book
        // to author.books. Note: touching author.books makes Hibernate load that
        // LAZY collection, which is one extra SELECT. That's the trade-off of keeping
        // both sides in sync, and it's why some teams skip the inverse side.)
        author.addBook(book);

        Book savedBook = bookRepository.save(book);   // INSERT; author_id = author.getId()
        return bookMapper.toResponse(savedBook);
    }

    // GET one book by id
    @Transactional(readOnly = true)
    public BookResponse getBookById(Long id) {
        // Mapping happens INSIDE the transaction: toResponse reads
        // book.getAuthor().getName(), which loads the LAZY author proxy.
        // Outside a transaction (with open-in-view=false), that would throw
        // LazyInitializationException.
        return bookMapper.toResponse(findBookOrThrow(id));
    }

    // GET all books, one page at a time
    @Transactional(readOnly = true)
    public PageResponse<BookResponse> getAllBooks(Pageable pageable) {
        // findAll(Pageable) is inherited from JpaRepository:
        // runs the paged SELECT (ORDER BY + OFFSET/LIMIT) and a COUNT query.
        Page<Book> books = bookRepository.findAll(pageable);

        // Page has its own map(): converts each item AND keeps the page info
        // (totals, page number). Mapping happens inside the transaction,
        // so the LAZY author can still be loaded for authorName.
        Page<BookResponse> responses = books.map(bookMapper::toResponse);

        return PageResponse.from(responses);
    }

    // PUT: update an existing book (can also move it to a different author)
    @Transactional
    public BookResponse updateBook(Long id, BookRequest request) {

        Book book = findBookOrThrow(id);

        // Duplicate check that EXCLUDES this book: keeping your own ISBN is fine,
        // taking another book's ISBN is not.
        if (bookRepository.existsByIsbnAndIdNot(request.isbn(), id)) {
            throw new DuplicateResourceException("A book with ISBN " + request.isbn() + " already exists");
        }

        // The (possibly new) author must exist
        Author author = findAuthorOrThrow(request.authorId());

        // Copies title, isbn, publishedYear (the mapper ignores author: see BookMapper)
        bookMapper.updateEntity(request, book);

        // Set the owning side. This is what Hibernate writes to author_id.
        book.setAuthor(author);

        Book savedBook = bookRepository.save(book);   // id present → UPDATE
        return bookMapper.toResponse(savedBook);
    }

    // DELETE a book
    @Transactional
    public void deleteBook(Long id) {
        Book book = findBookOrThrow(id);
        bookRepository.delete(book);
    }

    // --- Private helpers: "load or throw", written once ---

    private Book findBookOrThrow(Long id) {
        return bookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found with id: " + id));
    }

    private Author findAuthorOrThrow(Long authorId) {
        return authorRepository.findById(authorId)
                .orElseThrow(() -> new ResourceNotFoundException("Author not found with id: " + authorId));
    }

    // GET one author's books, one page at a time
    @Transactional(readOnly = true)
    public PageResponse<BookResponse> getBooksByAuthor(Long authorId, Pageable pageable) {

        // Check the author exists first. Without this, a missing author (id 99)
        // would just return an EMPTY page, which looks like "this author has no books".
        // The client deserves to know the author itself doesn't exist → 404.
        if (!authorRepository.existsById(authorId)) {
            throw new ResourceNotFoundException("Author not found with id: " + authorId);
        }

        // SELECT ... FROM books WHERE author_id = ? ORDER BY ... OFFSET ... + COUNT query
        Page<Book> books = bookRepository.findByAuthorId(authorId, pageable);

        return PageResponse.from(books.map(bookMapper::toResponse));
    }
}