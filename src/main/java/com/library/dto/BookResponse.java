package com.library.dto;

import com.library.domain.Book;

public record BookResponse(
        Long id,
        String isbn,
        String title,
        String author,
        int publicationYear,
        int totalCopies,
        int availableCopies,
        int borrowedCopies
) {
    public static BookResponse from(Book b) {
        return new BookResponse(b.getId(), b.getIsbn(), b.getTitle(), b.getAuthor(),
                b.getPublicationYear(), b.getTotalCopies(), b.getAvailableCopies(), b.getBorrowedCopies());
    }
}
