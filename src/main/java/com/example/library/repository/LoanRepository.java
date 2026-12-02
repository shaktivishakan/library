package com.example.library.repository;

import com.example.library.model.Loan;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;

public interface LoanRepository extends JpaRepository<Loan, Long> {
    boolean existsByBookIdAndReturnedOnIsNull(Long bookId);

    boolean existsByMemberIdAndReturnedOnIsNullAndDueDateBefore(Long memberId, LocalDate date);

    long countByMemberIdAndReturnedOnIsNull(Long memberId);


}