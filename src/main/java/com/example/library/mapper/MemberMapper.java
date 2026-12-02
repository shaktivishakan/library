package com.example.library.mapper;

import com.example.library.dto.MemberRequest;
import com.example.library.dto.MemberResponse;
import com.example.library.model.Member;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;

// Same three methods as AuthorMapper. All field names match, so no @Mapping is needed.
@Mapper(componentModel = "spring")
public interface MemberMapper {

    // Entity → response DTO
    MemberResponse toResponse(Member member);

    // Request → new entity (POST). MapStruct uses the (name, email, phone) constructor.
    Member toEntity(MemberRequest request);

    // Request → existing entity (PUT). Modifies 'member' in place, keeping id + createdAt.
    void updateEntity(MemberRequest request, @MappingTarget Member member);
}