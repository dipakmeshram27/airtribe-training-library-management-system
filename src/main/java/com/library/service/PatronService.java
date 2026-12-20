package com.library.service;

import com.library.domain.Patron;
import com.library.dto.PatronRequest;
import com.library.dto.PatronResponse;
import com.library.exception.DuplicateResourceException;
import com.library.exception.ResourceNotFoundException;
import com.library.patron.PatronFactory;
import com.library.repository.PatronRepository;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class PatronService {

    private static final Logger log = LoggerFactory.getLogger(PatronService.class);

    private final PatronRepository patronRepository;
    private final PatronFactory patronFactory;

    public PatronService(PatronRepository patronRepository, PatronFactory patronFactory) {
        this.patronRepository = patronRepository;
        this.patronFactory = patronFactory;
    }

    public PatronResponse register(PatronRequest request) {
        String email = patronFactory.normalizeEmail(request.email());
        if (patronRepository.findByEmailIgnoreCase(email).isPresent()) {
            throw new DuplicateResourceException("Patron with email", email);
        }
        Patron patron = patronFactory.create(request.name(), email, request.membershipType());
        if (request.active() != null) {
            patron.setActive(request.active());
        }
        patron = patronRepository.save(patron);
        log.info("Registered patron id={} email={} type={}", patron.getId(), email, patron.getMembershipType());
        return PatronResponse.from(patron);
    }

    public PatronResponse update(Long id, PatronRequest request) {
        Patron patron = find(id);
        String email = patronFactory.normalizeEmail(request.email());
        patronRepository.findByEmailIgnoreCase(email)
                .filter(other -> !other.getId().equals(id))
                .ifPresent(other -> {
                    throw new DuplicateResourceException("Patron with email", email);
                });
        patron.updateDetails(patronFactory.normalizeName(request.name()), email,
                request.membershipType() != null ? request.membershipType() : patron.getMembershipType());
        if (request.active() != null) {
            patron.setActive(request.active());
        }
        log.info("Updated patron id={}", id);
        return PatronResponse.from(patron);
    }

    @Transactional(readOnly = true)
    public PatronResponse get(Long id) {
        return PatronResponse.from(find(id));
    }

    @Transactional(readOnly = true)
    public List<PatronResponse> list() {
        return patronRepository.findAll().stream().map(PatronResponse::from).toList();
    }

    private Patron find(Long id) {
        return patronRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Patron", id));
    }
}
