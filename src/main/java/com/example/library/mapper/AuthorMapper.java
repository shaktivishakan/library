package com.example.library.mapper;

import com.example.library.dto.AuthorRequest;
import com.example.library.dto.AuthorResponse;
import com.example.library.model.Author;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;

// componentModel = "spring": the generated class gets @Component,
// so Spring can inject AuthorMapper into our services.
@Mapper(componentModel = "spring")
public interface AuthorMapper {

    // Entity → response DTO.
    // All field names match (id, name, nationality, birthDate, createdAt),
    // so MapStruct maps them automatically, with no @Mapping needed.
    AuthorResponse toResponse(Author author);

    // Request DTO → new entity (used for POST).
    // Author has a public constructor (name, nationality, birthDate);
    // MapStruct calls it, matching constructor parameter names to request fields.
    // id and createdAt are left alone: no setters, not in the constructor.
    Author toEntity(AuthorRequest request);

    // Copy request values onto an EXISTING entity (used for PUT).
    // @MappingTarget = "don't create a new Author, modify this one".
    // That keeps its id and createdAt, and Hibernate saves the changes as an UPDATE.
    void updateEntity(AuthorRequest request, @MappingTarget Author author);
}