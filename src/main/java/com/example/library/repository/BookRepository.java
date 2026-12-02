package com.example.library.repository;

import com.example.library.model.Book;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;


@Repository
public interface BookRepository extends JpaRepository<Book, Long> {

    // Derived query: Spring Data reads the METHOD NAME and generates the SQL.
    // existsBy + Isbn → SELECT ... FROM books WHERE isbn = ?  (returns true/false)
    boolean existsByIsbn(String isbn);

    // Used on update: "does ANOTHER book (not this one) already have this ISBN?"
    // existsBy + Isbn + And + IdNot → ... WHERE isbn = ? AND id <> ?
    boolean existsByIsbnAndIdNot(String isbn, Long id);

    // Derived query through a relationship:
    // countBy + Author + Id → Spring Data follows Book.author, then Author.id.
    // SQL: SELECT COUNT(*) FROM books WHERE author_id = ?
    long countByAuthorId(Long authorId);

    // Derived query through the relationship, with paging:
    // findBy + Author + Id → WHERE author_id = ?
    // The Pageable parameter adds ORDER BY + OFFSET/LIMIT, and Page<> adds a COUNT query.
        Page<Book> findByAuthorId(Long authorId, Pageable pageable);
}
