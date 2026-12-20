package com.library.repository;

import com.library.domain.Patron;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PatronRepository extends JpaRepository<Patron, Long> {

    Optional<Patron> findByEmailIgnoreCase(String email);
}
