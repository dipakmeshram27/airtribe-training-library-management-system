package com.library.service;

import com.library.domain.Book;
import com.library.dto.BookRequest;
import com.library.dto.BookResponse;
import com.library.event.LibraryEvent;
import com.library.event.LibraryEventPublisher;
import com.library.exception.DuplicateResourceException;
import com.library.exception.ResourceNotFoundException;
import com.library.repository.BookRepository;
import com.library.search.BookSearchStrategy;
import com.library.search.Isbns;
import com.library.search.SearchType;
import java.time.Instant;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Catalogue management: add / update / remove / search. */
@Service
@Transactional
public class BookService {

    private static final Logger log = LoggerFactory.getLogger(BookService.class);

    private final BookRepository bookRepository;
    private final LibraryEventPublisher events;
    private final Map<SearchType, BookSearchStrategy> searchStrategies = new EnumMap<>(SearchType.class);

    public BookService(BookRepository bookRepository,
                       LibraryEventPublisher events,
                       List<BookSearchStrategy> strategies) {
        this.bookRepository = bookRepository;
        this.events = events;
        strategies.forEach(s -> searchStrategies.put(s.type(), s));
    }

    public BookResponse add(BookRequest request) {
        String isbn = Isbns.normalize(request.isbn());
        if (bookRepository.findByIsbn(isbn).isPresent()) {
            throw new DuplicateResourceException("Book with ISBN", isbn);
        }
        Book book = bookRepository.save(new Book(isbn, request.title().trim(), request.author().trim(),
                request.publicationYear(), request.copies()));
        log.info("Added book id={} isbn={} title='{}' copies={}", book.getId(), isbn, book.getTitle(), book.getTotalCopies());
        events.publish(new LibraryEvent.BookAdded(book.getId(), book.getTitle(), book.getTotalCopies(), Instant.now()));
        return BookResponse.from(book);
    }

    public BookResponse update(Long id, BookRequest request) {
        Book book = getActiveBook(id);
        String isbn = Isbns.normalize(request.isbn());
        bookRepository.findByIsbn(isbn)
                .filter(other -> !other.getId().equals(id))
                .ifPresent(other -> {
                    throw new DuplicateResourceException("Book with ISBN", isbn);
                });
        book.updateDetails(isbn, request.title().trim(), request.author().trim(), request.publicationYear());
        book.changeTotalCopies(request.copies());
        log.info("Updated book id={}", id);
        return BookResponse.from(book);
    }

    /** Soft delete: refused while copies are on loan; history stays intact. */
    public void remove(Long id) {
        Book book = getActiveBook(id);
        book.retire();
        log.info("Removed book id={} title='{}'", id, book.getTitle());
        events.publish(new LibraryEvent.BookRemoved(id, book.getTitle(), Instant.now()));
    }

    @Transactional(readOnly = true)
    public BookResponse get(Long id) {
        return BookResponse.from(getActiveBook(id));
    }

    @Transactional(readOnly = true)
    public List<BookResponse> list() {
        return bookRepository.findByRetiredFalseOrderByTitleAsc().stream().map(BookResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<BookResponse> search(SearchType type, String query) {
        if (query == null || query.isBlank()) {
            throw new IllegalArgumentException("Search query must not be blank");
        }
        BookSearchStrategy strategy = searchStrategies.get(type);
        if (strategy == null) {
            throw new IllegalArgumentException("Unsupported search type: " + type);
        }
        log.debug("Searching books by {} for '{}'", type, query);
        return strategy.search(query).stream().map(BookResponse::from).toList();
    }

    private Book getActiveBook(Long id) {
        return bookRepository.findByIdAndRetiredFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("Book", id));
    }
}
