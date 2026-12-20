package com.library.service;

import com.library.domain.Book;
import com.library.domain.LoanRecord;
import com.library.domain.Patron;
import com.library.dto.CheckoutRequest;
import com.library.dto.LoanResponse;
import com.library.event.LibraryEvent;
import com.library.event.LibraryEventPublisher;
import com.library.exception.BusinessRuleViolationException;
import com.library.exception.LoanLimitExceededException;
import com.library.exception.ResourceNotFoundException;
import com.library.lending.policy.LoanPolicy;
import com.library.lending.policy.LoanPolicyResolver;
import com.library.repository.BookRepository;
import com.library.repository.LoanRepository;
import com.library.repository.PatronRepository;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Checkout / return workflow and borrowing history. */
@Service
@Transactional
public class LendingService {

    private static final Logger log = LoggerFactory.getLogger(LendingService.class);

    private final LoanRepository loanRepository;
    private final BookRepository bookRepository;
    private final PatronRepository patronRepository;
    private final LoanPolicyResolver policyResolver;
    private final LibraryEventPublisher events;

    public LendingService(LoanRepository loanRepository,
                          BookRepository bookRepository,
                          PatronRepository patronRepository,
                          LoanPolicyResolver policyResolver,
                          LibraryEventPublisher events) {
        this.loanRepository = loanRepository;
        this.bookRepository = bookRepository;
        this.patronRepository = patronRepository;
        this.policyResolver = policyResolver;
        this.events = events;
    }

    public LoanResponse checkout(CheckoutRequest request) {
        Patron patron = patronRepository.findById(request.patronId())
                .orElseThrow(() -> new ResourceNotFoundException("Patron", request.patronId()));
        Book book = bookRepository.findByIdAndRetiredFalse(request.bookId())
                .orElseThrow(() -> new ResourceNotFoundException("Book", request.bookId()));

        if (!patron.isActive()) {
            throw new BusinessRuleViolationException("Patron '" + patron.getName() + "' is not active");
        }

        LoanPolicy policy = policyResolver.resolve(patron.getMembershipType());
        if (loanRepository.countByPatronIdAndReturnDateIsNull(patron.getId()) >= policy.maxActiveLoans()) {
            log.warn("Checkout refused: patron {} reached limit {}", patron.getId(), policy.maxActiveLoans());
            throw new LoanLimitExceededException(patron.getName(), policy.maxActiveLoans());
        }
        if (loanRepository.existsByBookIdAndPatronIdAndReturnDateIsNull(book.getId(), patron.getId())) {
            throw new BusinessRuleViolationException(
                    "Patron '" + patron.getName() + "' already has '" + book.getTitle() + "' on loan");
        }

        book.borrowCopy(); // throws NoCopiesAvailableException when none left
        LocalDate today = LocalDate.now();
        LoanRecord loan = loanRepository.save(
                new LoanRecord(book, patron, today, today.plusDays(policy.loanPeriodDays())));

        log.info("Checkout loanId={} bookId={} patronId={} due={}", loan.getId(), book.getId(), patron.getId(), loan.getDueDate());
        events.publish(new LibraryEvent.BookCheckedOut(loan.getId(), book.getId(), book.getTitle(),
                patron.getId(), loan.getDueDate(), book.getAvailableCopies(), Instant.now()));
        return LoanResponse.from(loan, today);
    }

    public LoanResponse returnBook(Long loanId) {
        LoanRecord loan = loanRepository.findById(loanId)
                .orElseThrow(() -> new ResourceNotFoundException("Loan", loanId));
        if (loan.isReturned()) {
            throw new BusinessRuleViolationException("Loan " + loanId + " was already returned");
        }
        LocalDate today = LocalDate.now();
        boolean overdue = today.isAfter(loan.getDueDate());

        loan.markReturned(today);
        loan.getBook().returnCopy();

        log.info("Return loanId={} bookId={} patronId={} overdue={}",
                loanId, loan.getBook().getId(), loan.getPatron().getId(), overdue);
        events.publish(new LibraryEvent.BookReturned(loanId, loan.getBook().getId(), loan.getBook().getTitle(),
                loan.getPatron().getId(), overdue, Instant.now()));
        return LoanResponse.from(loan, today);
    }

    @Transactional(readOnly = true)
    public List<LoanResponse> historyForPatron(Long patronId) {
        if (!patronRepository.existsById(patronId)) {
            throw new ResourceNotFoundException("Patron", patronId);
        }
        LocalDate today = LocalDate.now();
        return loanRepository.findByPatronIdOrderByCheckoutDateDescIdDesc(patronId).stream()
                .map(l -> LoanResponse.from(l, today)).toList();
    }

    @Transactional(readOnly = true)
    public List<LoanResponse> activeLoans() {
        LocalDate today = LocalDate.now();
        return loanRepository.findByReturnDateIsNullOrderByDueDateAsc().stream()
                .map(l -> LoanResponse.from(l, today)).toList();
    }

    @Transactional(readOnly = true)
    public List<LoanResponse> overdueLoans() {
        LocalDate today = LocalDate.now();
        return loanRepository.findByReturnDateIsNullAndDueDateBeforeOrderByDueDateAsc(today).stream()
                .map(l -> LoanResponse.from(l, today)).toList();
    }
}
