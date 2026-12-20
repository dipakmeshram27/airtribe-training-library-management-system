package com.library.service;

import com.library.dto.BookResponse;
import com.library.dto.InventorySummary;
import com.library.repository.BookRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Read-only view of what is on the shelves and what is out on loan. */
@Service
@Transactional(readOnly = true)
public class InventoryService {

    private final BookRepository bookRepository;

    public InventoryService(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    public InventorySummary summary() {
        long total = bookRepository.sumTotalCopies();
        long available = bookRepository.sumAvailableCopies();
        return new InventorySummary(bookRepository.countByRetiredFalse(), total, available, total - available);
    }

    public List<BookResponse> availableBooks() {
        return bookRepository.findByRetiredFalseAndAvailableCopiesGreaterThanOrderByTitleAsc(0)
                .stream().map(BookResponse::from).toList();
    }

    /** Titles that have at least one copy currently on loan. */
    public List<BookResponse> borrowedBooks() {
        return bookRepository.findWithBorrowedCopies().stream().map(BookResponse::from).toList();
    }
}
