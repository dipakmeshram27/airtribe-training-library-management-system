package com.library.event;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/** Writes an audit-trail line for every library event. */
@Component
public class AuditLogListener implements LibraryEventListener {

    private static final Logger log = LoggerFactory.getLogger("library.audit");

    @Override
    public void onEvent(LibraryEvent event) {
        switch (event) {
            case LibraryEvent.BookAdded e ->
                    log.info("BOOK_ADDED bookId={} title='{}' copies={}", e.bookId(), e.title(), e.copies());
            case LibraryEvent.BookRemoved e ->
                    log.info("BOOK_REMOVED bookId={} title='{}'", e.bookId(), e.title());
            case LibraryEvent.BookCheckedOut e ->
                    log.info("BOOK_CHECKED_OUT loanId={} bookId={} patronId={} due={}",
                            e.loanId(), e.bookId(), e.patronId(), e.dueDate());
            case LibraryEvent.BookReturned e ->
                    log.info("BOOK_RETURNED loanId={} bookId={} patronId={} overdue={}",
                            e.loanId(), e.bookId(), e.patronId(), e.overdue());
        }
    }
}
