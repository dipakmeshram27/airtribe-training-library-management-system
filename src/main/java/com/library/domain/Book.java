package com.library.domain;

import com.library.exception.BusinessRuleViolationException;
import com.library.exception.NoCopiesAvailableException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

/**
 * A title held by the library, with a number of physical copies.
 * Encapsulates its own inventory invariants (0 <= available <= total).
 */
@Entity
@Table(name = "books", indexes = {
        @Index(name = "idx_books_title", columnList = "title"),
        @Index(name = "idx_books_author", columnList = "author")
})
public class Book extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 40)
    private String isbn;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false)
    private String author;

    @Column(nullable = false)
    private int publicationYear;

    @Column(nullable = false)
    private int totalCopies;

    @Column(nullable = false)
    private int availableCopies;

    /** Soft-delete flag: retired books stay in the DB so loan history keeps its references. */
    @Column(nullable = false)
    private boolean retired;

    /** Optimistic lock: prevents two concurrent checkouts from taking the last copy. */
    @Version
    private long version;

    protected Book() {
        // for JPA
    }

    public Book(String isbn, String title, String author, int publicationYear, int totalCopies) {
        this.isbn = isbn;
        this.title = title;
        this.author = author;
        this.publicationYear = publicationYear;
        this.totalCopies = totalCopies;
        this.availableCopies = totalCopies;
    }

    // ---- behaviour ----

    public boolean isAvailable() {
        return availableCopies > 0;
    }

    public int getBorrowedCopies() {
        return totalCopies - availableCopies;
    }

    public void borrowCopy() {
        if (availableCopies <= 0) {
            throw new NoCopiesAvailableException(title);
        }
        availableCopies--;
    }

    public void returnCopy() {
        if (availableCopies >= totalCopies) {
            throw new IllegalStateException("All copies of '" + title + "' are already in the library");
        }
        availableCopies++;
    }

    public void updateDetails(String isbn, String title, String author, int publicationYear) {
        this.isbn = isbn;
        this.title = title;
        this.author = author;
        this.publicationYear = publicationYear;
    }

    /** Changes the number of owned copies without touching copies that are currently on loan. */
    public void changeTotalCopies(int newTotal) {
        int borrowed = getBorrowedCopies();
        if (newTotal < borrowed) {
            throw new BusinessRuleViolationException(
                    "Cannot reduce copies of '" + title + "' to " + newTotal + ": " + borrowed + " are on loan");
        }
        this.totalCopies = newTotal;
        this.availableCopies = newTotal - borrowed;
    }

    /** Soft-deletes the book and frees its ISBN so the same ISBN can be catalogued again. */
    public void retire() {
        if (getBorrowedCopies() > 0) {
            throw new BusinessRuleViolationException(
                    "Cannot remove '" + title + "': " + getBorrowedCopies() + " copies are on loan");
        }
        this.retired = true;
        this.isbn = isbn + "~" + id;
    }

    // ---- getters ----

    public Long getId() {
        return id;
    }

    public String getIsbn() {
        return isbn;
    }

    public String getTitle() {
        return title;
    }

    public String getAuthor() {
        return author;
    }

    public int getPublicationYear() {
        return publicationYear;
    }

    public int getTotalCopies() {
        return totalCopies;
    }

    public int getAvailableCopies() {
        return availableCopies;
    }

    public boolean isRetired() {
        return retired;
    }
}
