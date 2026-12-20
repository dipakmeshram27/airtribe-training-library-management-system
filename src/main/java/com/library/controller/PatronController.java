package com.library.controller;

import com.library.dto.LoanResponse;
import com.library.dto.PatronRequest;
import com.library.dto.PatronResponse;
import com.library.service.LendingService;
import com.library.service.PatronService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/patrons")
public class PatronController {

    private final PatronService patronService;
    private final LendingService lendingService;

    public PatronController(PatronService patronService, LendingService lendingService) {
        this.patronService = patronService;
        this.lendingService = lendingService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PatronResponse register(@Valid @RequestBody PatronRequest request) {
        return patronService.register(request);
    }

    @GetMapping
    public List<PatronResponse> list() {
        return patronService.list();
    }

    @GetMapping("/{id}")
    public PatronResponse get(@PathVariable Long id) {
        return patronService.get(id);
    }

    @PutMapping("/{id}")
    public PatronResponse update(@PathVariable Long id, @Valid @RequestBody PatronRequest request) {
        return patronService.update(id, request);
    }

    /** Full borrowing history of a patron, newest first. */
    @GetMapping("/{id}/history")
    public List<LoanResponse> history(@PathVariable Long id) {
        return lendingService.historyForPatron(id);
    }
}
