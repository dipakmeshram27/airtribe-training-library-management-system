package com.library.event;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/** Warns librarians when the last copy of a title leaves, or a late book comes back. */
@Component
public class LowStockListener implements LibraryEventListener {

    private static final Logger log = LoggerFactory.getLogger(LowStockListener.class);

    @Override
    public void onEvent(LibraryEvent event) {
        if (event instanceof LibraryEvent.BookCheckedOut e && e.copiesRemaining() == 0) {
            log.warn("All copies of '{}' (bookId={}) are now on loan", e.title(), e.bookId());
        } else if (event instanceof LibraryEvent.BookReturned e && e.overdue()) {
            log.warn("Overdue return: '{}' (loanId={}, patronId={})", e.title(), e.loanId(), e.patronId());
        }
    }
}
