package com.example.library.repository;


import com.example.library.model.Author;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AuthorRepository extends JpaRepository<Author, Long> {

    // Empty body for now. Spring Data generates the implementation

    // (save, findById, findAll, deleteById, ...) at runtime.

}