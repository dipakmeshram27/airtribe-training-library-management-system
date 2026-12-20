package com.library.search;

import com.library.domain.Book;
import com.library.repository.BookRepository;
import java.util.List;
import org.springframework.stereotype.Component;

/** Exact match on the normalised ISBN (hyphens/spaces ignored). */
@Component
public class IsbnSearchStrategy implements BookSearchStrategy {

    private final BookRepository bookRepository;

    public IsbnSearchStrategy(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    @Override
    public SearchType type() {
        return SearchType.ISBN;
    }

    @Override
    public List<Book> search(String query) {
        return bookRepository.findByIsbn(Isbns.normalize(query)).map(List::of).orElseGet(List::of);
    }
}
