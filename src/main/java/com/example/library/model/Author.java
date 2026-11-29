package com.example.library.model;

import jakarta.persistence.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity                       // Marks this class as a JPA entity (mapped to a table)
@Table(name = "authors")      // Explicit table name; plural because the table holds many authors
public class Author {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // DB auto-increments the ID
    private Long id;          // Wrapper type: null = not saved yet

    // Schema constraint: VARCHAR(100) NOT NULL
    @Column(nullable = false, length = 100)
    private String name;

    private String nationality;   // Optional → nullable column, default VARCHAR(255)

    private LocalDate birthDate;  // Becomes column "birth_date" (Spring's naming strategy)

    // updatable = false → Hibernate never includes this column in UPDATE statements
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    // Required by JPA: Hibernate instantiates entities via reflection.
    // protected = Hibernate can use it, but other code is nudged towards the real constructor.
    protected Author() {
    }

    // Convenience constructor for our own code
    public Author(String name, String nationality, LocalDate birthDate) {
        this.name = name;
        this.nationality = nationality;
        this.birthDate = birthDate;
    }

    // Lifecycle callback: runs automatically just before the first INSERT
    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }

    // --- Getters and setters ---
    // No setter for id (the DB assigns it) or createdAt (set by @PrePersist)

    public Long getId() { return id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getNationality() { return nationality; }
    public void setNationality(String nationality) { this.nationality = nationality; }

    public LocalDate getBirthDate() { return birthDate; }
    public void setBirthDate(LocalDate birthDate) { this.birthDate = birthDate; }

    public LocalDateTime getCreatedAt() { return createdAt; }

    @OneToMany(mappedBy = "author")
    private List<Book> books = new ArrayList<>();

    public List<Book> getBooks() { return books; }

    // Keeps BOTH sides of the relationship in sync in memory.
    // Book.author is what actually gets saved (owning side);
    // adding to the list alone would NOT set author_id.
    public void addBook(Book book) {
        books.add(book);
        book.setAuthor(this);
    }
}