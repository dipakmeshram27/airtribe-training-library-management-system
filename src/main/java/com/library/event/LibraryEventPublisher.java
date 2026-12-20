package com.library.event;

import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

/**
 * Subject of the Observer pattern. Events raised inside a transaction are delivered only
 * after it commits, so observers never hear about changes that were rolled back.
 * A failing observer is logged and never breaks the business operation or other observers.
 */
@Component
public class LibraryEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(LibraryEventPublisher.class);

    private final List<LibraryEventListener> listeners;

    public LibraryEventPublisher(List<LibraryEventListener> listeners) {
        this.listeners = listeners;
    }

    public void publish(LibraryEvent event) {
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    dispatch(event);
                }
            });
        } else {
            dispatch(event);
        }
    }

    private void dispatch(LibraryEvent event) {
        for (LibraryEventListener listener : listeners) {
            try {
                listener.onEvent(event);
            } catch (RuntimeException ex) {
                log.error("Listener {} failed on {}", listener.getClass().getSimpleName(), event, ex);
            }
        }
    }
}
