package com.example.library.mapper;

import com.example.library.dto.BookRequest;
import com.example.library.dto.BookResponse;
import com.example.library.model.Book;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

// componentModel = "spring": the generated class gets @Component,
// so Spring can inject BookMapper into our services.
@Mapper(componentModel = "spring")
public interface BookMapper {

    // Entity → response DTO.
    // id, title, isbn, publishedYear, createdAt: same names on both → mapped automatically.
    // authorId and authorName don't exist on Book; they live on book.getAuthor(),
    // so we use dot notation to reach into the related entity.
    @Mapping(source = "author.id", target = "authorId")      // book.getAuthor().getId()
    @Mapping(source = "author.name", target = "authorName")  // book.getAuthor().getName()
    BookResponse toResponse(Book book);

    // NO toEntity method: creating a Book needs an Author entity,
    // which needs a DATABASE LOOKUP (authorRepository.findById).
    // Mappers never touch the database, so the service builds new Books itself.

    // Copy request values onto an EXISTING book (used for PUT).
    // @MappingTarget = modify this Book instead of creating a new one
    // (keeps its id and createdAt → Hibernate issues an UPDATE).
    // author is ignored: the request only has authorId (a Long), and turning that
    // into an Author needs a DB lookup, so the service calls book.setAuthor(...) itself.
    @Mapping(target = "author", ignore = true)
    void updateEntity(BookRequest request, @MappingTarget Book book);
}