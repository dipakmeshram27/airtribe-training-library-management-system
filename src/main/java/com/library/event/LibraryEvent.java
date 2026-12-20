package com.library.event;

import java.time.Instant;
import java.time.LocalDate;

/** Sealed hierarchy of everything observers can be told about. */
public sealed interface LibraryEvent {

    Instant occurredAt();

    record BookAdded(Long bookId, String title, int copies, Instant occurredAt) implements LibraryEvent {
    }

    record BookRemoved(Long bookId, String title, Instant occurredAt) implements LibraryEvent {
    }

    record BookCheckedOut(Long loanId, Long bookId, String title, Long patronId, LocalDate dueDate,
                          int copiesRemaining, Instant occurredAt) implements LibraryEvent {
    }

    record BookReturned(Long loanId, Long bookId, String title, Long patronId, boolean overdue,
                        Instant occurredAt) implements LibraryEvent {
    }
}
