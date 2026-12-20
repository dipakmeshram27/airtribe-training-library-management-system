package com.library.repository;

import com.library.domain.LoanRecord;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface LoanRepository extends JpaRepository<LoanRecord, Long> {

    long countByPatronIdAndReturnDateIsNull(Long patronId);

    boolean existsByBookIdAndPatronIdAndReturnDateIsNull(Long bookId, Long patronId);

    // Book and patron are loaded in the same query with JOIN FETCH to avoid N+1 lazy loads.

    @Query("""
            select l from LoanRecord l
            join fetch l.book
            join fetch l.patron
            where l.patron.id = :patronId
            order by l.checkoutDate desc, l.id desc
            """)
    List<LoanRecord> findByPatronIdOrderByCheckoutDateDescIdDesc(@Param("patronId") Long patronId);

    @Query("""
            select l from LoanRecord l
            join fetch l.book
            join fetch l.patron
            where l.returnDate is null
            order by l.dueDate asc
            """)
    List<LoanRecord> findByReturnDateIsNullOrderByDueDateAsc();

    @Query("""
            select l from LoanRecord l
            join fetch l.book
            join fetch l.patron
            where l.returnDate is null and l.dueDate < :date
            order by l.dueDate asc
            """)
    List<LoanRecord> findByReturnDateIsNullAndDueDateBeforeOrderByDueDateAsc(@Param("date") LocalDate date);
}
