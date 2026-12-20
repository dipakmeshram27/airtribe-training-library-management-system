package com.library.search;

import com.library.domain.Book;
import com.library.repository.BookRepository;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class TitleSearchStrategy implements BookSearchStrategy {

    private final BookRepository bookRepository;

    public TitleSearchStrategy(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    @Override
    public SearchType type() {
        return SearchType.TITLE;
    }

    @Override
    public List<Book> search(String query) {
        return bookRepository.findByTitleContainingIgnoreCaseAndRetiredFalseOrderByTitleAsc(query.trim());
    }
}
