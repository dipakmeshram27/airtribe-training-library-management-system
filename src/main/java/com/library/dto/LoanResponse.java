package com.library.dto;

import com.library.domain.LoanRecord;
import com.library.domain.LoanStatus;
import java.time.LocalDate;

public record LoanResponse(
        Long id,
        Long bookId,
        String bookTitle,
        Long patronId,
        String patronName,
        LocalDate checkoutDate,
        LocalDate dueDate,
        LocalDate returnDate,
        LoanStatus status
) {
    public static LoanResponse from(LoanRecord l, LocalDate today) {
        return new LoanResponse(l.getId(), l.getBook().getId(), l.getBook().getTitle(),
                l.getPatron().getId(), l.getPatron().getName(),
                l.getCheckoutDate(), l.getDueDate(), l.getReturnDate(), l.statusOn(today));
    }
}
