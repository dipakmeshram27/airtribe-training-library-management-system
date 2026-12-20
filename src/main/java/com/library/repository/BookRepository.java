package com.library.repository;

import com.library.domain.Book;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface BookRepository extends JpaRepository<Book, Long> {

    Optional<Book> findByIdAndRetiredFalse(Long id);

    /** Retired books have their ISBN suffixed, so a plain lookup never matches them. */
    Optional<Book> findByIsbn(String isbn);

    List<Book> findByRetiredFalseOrderByTitleAsc();

    List<Book> findByTitleContainingIgnoreCaseAndRetiredFalseOrderByTitleAsc(String title);

    List<Book> findByAuthorContainingIgnoreCaseAndRetiredFalseOrderByTitleAsc(String author);

    List<Book> findByRetiredFalseAndAvailableCopiesGreaterThanOrderByTitleAsc(int minAvailable);

    @Query("select b from Book b where b.retired = false and b.availableCopies < b.totalCopies order by b.title")
    List<Book> findWithBorrowedCopies();

    long countByRetiredFalse();

    @Query("select coalesce(sum(b.totalCopies), 0L) from Book b where b.retired = false")
    long sumTotalCopies();

    @Query("select coalesce(sum(b.availableCopies), 0L) from Book b where b.retired = false")
    long sumAvailableCopies();
}
