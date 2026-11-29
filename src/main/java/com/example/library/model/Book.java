package com.example.library.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity                     // JPA entity → mapped to a table
@Table(name = "books")      // Explicit plural table name
public class Book {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // DB auto-increments the ID
    private Long id;        // Wrapper type: null = not saved yet

    // Schema: VARCHAR(200) NOT NULL
    @Column(nullable = false, length = 200)
    private String title;

    // Schema: VARCHAR(20) NOT NULL + UNIQUE constraint
    // (ISBN-13 with hyphens is 17 chars, so 20 leaves headroom)
    @Column(nullable = false, length = 20, unique = true)
    private String isbn;

    // Optional: null = unknown year. Column name → published_year
    private Integer publishedYear;

    // Many books → one author. This side OWNS the relationship
    // because the books table holds the foreign key column.
    // LAZY = the author is only loaded from the DB when actually accessed.
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    // The FK column in the books table: author_id → authors.id
    @JoinColumn(name = "author_id", nullable = false)
    private Author author;

    // Set once on insert, never changed by UPDATE statements
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    // Required by JPA (Hibernate creates entities via reflection).
    // protected: usable by Hibernate, discouraged for our own code.
    protected Book() {
    }

    // Convenience constructor for our own code
    public Book(String title, String isbn, Integer publishedYear, Author author) {
        this.title = title;
        this.isbn = isbn;
        this.publishedYear = publishedYear;
        this.author = author;
    }

    // Lifecycle callback: runs automatically just before the first INSERT
    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }

    // --- Getters and setters ---
    // No setters for id (DB assigns it) or createdAt (set by @PrePersist)

    public Long getId() { return id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getIsbn() { return isbn; }
    public void setIsbn(String isbn) { this.isbn = isbn; }

    public Integer getPublishedYear() { return publishedYear; }
    public void setPublishedYear(Integer publishedYear) { this.publishedYear = publishedYear; }

    public Author getAuthor() { return author; }
    public void setAuthor(Author author) { this.author = author; }

    public LocalDateTime getCreatedAt() { return createdAt; }
}