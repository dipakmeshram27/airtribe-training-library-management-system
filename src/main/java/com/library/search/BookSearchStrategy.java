package com.library.search;

import com.library.domain.Book;
import java.util.List;

/**
 * Strategy pattern: one implementation per way of searching the catalogue.
 * New search types are added by creating a new {@code @Component}; no existing class changes (OCP).
 */
public interface BookSearchStrategy {

    SearchType type();

    List<Book> search(String query);
}
