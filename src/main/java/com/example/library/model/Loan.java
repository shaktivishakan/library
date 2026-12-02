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

import java.time.LocalDate;
import java.time.LocalDateTime;

// One row = one borrowing event: which member borrowed which book, and when.
// This is the "join entity" that turns members ⇄ books (many-to-many)
// into two many-to-one relationships with extra data (the dates).
@Entity
@Table(name = "loans")
public class Loan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Many loans → one member. Owning side: loans table holds member_id.
    // Same pattern as Book.author.
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "member_id", nullable = false)
    private Member member;

    // Many loans → one book (a book is borrowed many times over its life).
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "book_id", nullable = false)
    private Book book;

    // The day the book was borrowed. LocalDate = a date without a time.
    // Never changes after the loan is created.
    @Column(nullable = false, updatable = false)
    private LocalDate borrowedOn;

    // The day the book must be returned by
    @Column(nullable = false)
    private LocalDate dueDate;

    // The day it was actually returned.
    // NULL = the book is still out. This one column holds the loan's state.
    private LocalDate returnedOn;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    protected Loan() {
    }

    // A new loan always starts "active": returnedOn is left null.
    // The service (Phase 7) decides borrowedOn and dueDate.
    public Loan(Member member, Book book, LocalDate borrowedOn, LocalDate dueDate) {
        this.member = member;
        this.book = book;
        this.borrowedOn = borrowedOn;
        this.dueDate = dueDate;
    }

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }

    // --- Behaviour: methods that answer questions about this loan ---

    // Still out? Derived from returnedOn, so it can never disagree with the data.
    public boolean isReturned() {
        return returnedOn != null;
    }

    // Overdue = not returned AND the due date has passed.
    // 'today' is passed in rather than calling LocalDate.now() inside,
    // so the caller controls the date (makes this easy to test later).
    public boolean isOverdue(LocalDate today) {
        return !isReturned() && today.isAfter(dueDate);
    }

    // Record the return. The ONLY way returnedOn changes, so the rules live here.
    public void markReturned(LocalDate returnDate) {
        if (isReturned()) {
            throw new IllegalStateException("Loan " + id + " has already been returned");
        }
        this.returnedOn = returnDate;
    }

    // --- Getters only: no setters ---
    // A loan's member, book and dates are never edited freely;
    // they change only through the constructor and markReturned().
    public Long getId() { return id; }
    public Member getMember() { return member; }
    public Book getBook() { return book; }
    public LocalDate getBorrowedOn() { return borrowedOn; }
    public LocalDate getDueDate() { return dueDate; }
    public LocalDate getReturnedOn() { return returnedOn; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}