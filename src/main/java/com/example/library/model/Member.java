package com.example.library.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "members")
public class Member {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // VARCHAR(100) NOT NULL
    @Column(nullable = false, length = 100)
    private String name;

    // VARCHAR(150) NOT NULL + UNIQUE: two members can't share an email
    @Column(nullable = false, length = 150, unique = true)
    private String email;

    // Optional → nullable column
    @Column(length = 20)
    private String phone;

    // Set once on insert, never included in UPDATE statements
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    // No List<Loan> here: the relationship is one-directional (only Loan knows its member).
    // A member's loans are fetched with a repository query when needed (Phase 7).

    // Required by JPA (reflection); protected discourages use in our own code
    protected Member() {
    }

    public Member(String name, String email, String phone) {
        this.name = name;
        this.email = email;
        this.phone = phone;
    }

    // Runs just before the first INSERT
    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }

    // No setters for id (DB assigns it) or createdAt (set by @PrePersist)
    public Long getId() { return id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public LocalDateTime getCreatedAt() { return createdAt; }
}