package com.example.library.service;

import com.example.library.dto.BorrowRequest;
import com.example.library.dto.LoanResponse;
import com.example.library.exception.BusinessRuleException;
import com.example.library.exception.ResourceNotFoundException;
import com.example.library.mapper.LoanMapper;
import com.example.library.model.Book;
import com.example.library.model.Loan;
import com.example.library.model.Member;
import com.example.library.repository.BookRepository;
import com.example.library.repository.LoanRepository;
import com.example.library.repository.MemberRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
public class LoanService {

    // Library policy as named constants: one place to change them,
    // and the code reads "MAX_ACTIVE_LOANS" instead of a mysterious 3.
    // static final + UPPER_CASE = the Java convention for constants.
    private static final int MAX_ACTIVE_LOANS = 3;
    private static final int LOAN_PERIOD_DAYS = 14;

    // A loan touches three tables, so the service needs three repositories
    private final LoanRepository loanRepository;
    private final MemberRepository memberRepository;
    private final BookRepository bookRepository;
    private final LoanMapper loanMapper;

    public LoanService(LoanRepository loanRepository,
                       MemberRepository memberRepository,
                       BookRepository bookRepository,
                       LoanMapper loanMapper) {
        this.loanRepository = loanRepository;
        this.memberRepository = memberRepository;
        this.bookRepository = bookRepository;
        this.loanMapper = loanMapper;
    }

    // POST /api/loans: borrow a book.
    // ONE transaction for all checks + the insert:
    // if anything fails, nothing is saved.
    @Transactional
    public LoanResponse borrowBook(BorrowRequest request) {

        // Read "today" once, so every rule below uses the same date
        LocalDate today = LocalDate.now();

        // Rules 1 + 2: both must exist (404 otherwise)
        Member member = memberRepository.findById(request.memberId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Member not found with id: " + request.memberId()));

        Book book = bookRepository.findById(request.bookId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Book not found with id: " + request.bookId()));

        // Rule 3: the book must be on the shelf
        if (loanRepository.existsByBookIdAndReturnedOnIsNull(book.getId())) {
            throw new BusinessRuleException(
                    "Book '" + book.getTitle() + "' is already borrowed");
        }

        // Rule 4: no borrowing while holding an overdue book
        if (loanRepository.existsByMemberIdAndReturnedOnIsNullAndDueDateBefore(member.getId(), today)) {
            throw new BusinessRuleException(
                    "Member " + member.getName() + " has overdue books and must return them first");
        }

        // Rule 5: at most MAX_ACTIVE_LOANS books out at once
        long activeLoans = loanRepository.countByMemberIdAndReturnedOnIsNull(member.getId());
        if (activeLoans >= MAX_ACTIVE_LOANS) {
            throw new BusinessRuleException(
                    "Member " + member.getName() + " already has " + activeLoans
                            + " books borrowed (maximum is " + MAX_ACTIVE_LOANS + ")");
        }

        // All rules passed: create the loan.
        // The SERVER decides the dates; the client only said who and what.
        Loan loan = new Loan(member, book, today, today.plusDays(LOAN_PERIOD_DAYS));
        Loan savedLoan = loanRepository.save(loan);

        return loanMapper.toResponse(savedLoan);
    }

    // Return a borrowed book.
// The loan is NOT deleted: it's kept as history, with returnedOn filled in.
    @Transactional
    public LoanResponse returnBook(Long loanId) {

        // Rule 1: the loan must exist (404 otherwise)
        Loan loan = loanRepository.findById(loanId)
                .orElseThrow(() -> new ResourceNotFoundException("Loan not found with id: " + loanId));

        // Rule 2: can't return the same loan twice (409)
        if (loan.isReturned()) {
            throw new BusinessRuleException(
                    "Loan " + loanId + " was already returned on " + loan.getReturnedOn());
        }

        // Record the return through the entity's own method.
        // markReturned() is the ONLY way returnedOn can change (Loan has no setters).
        loan.markReturned(LocalDate.now());

        // returnedOn changed → id is present → Hibernate runs an UPDATE
        Loan savedLoan = loanRepository.save(loan);

        return loanMapper.toResponse(savedLoan);
    }
}