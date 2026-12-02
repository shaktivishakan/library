package com.example.library.mapper;

import com.example.library.dto.LoanResponse;
import com.example.library.model.Loan;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface LoanMapper {

    // Dot notation through BOTH relationships, as in BookMapper
    @Mapping(source = "member.id", target = "memberId")
    @Mapping(source = "member.name", target = "memberName")
    @Mapping(source = "book.id", target = "bookId")
    @Mapping(source = "book.title", target = "bookTitle")
    // 'returned' needs no @Mapping: Loan.isReturned() is a boolean getter for a
    // property named "returned", so MapStruct matches it by name automatically.
    //
    // 'overdue' is different: isOverdue(LocalDate today) takes a parameter,
    // so it isn't a getter and MapStruct can't call it on its own.
    // expression = a piece of Java code MapStruct copies into the generated class.
    @Mapping(target = "overdue", expression = "java(loan.isOverdue(java.time.LocalDate.now()))")
    LoanResponse toResponse(Loan loan);
}