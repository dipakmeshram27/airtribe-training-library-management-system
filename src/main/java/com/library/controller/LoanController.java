package com.library.controller;

import com.library.dto.CheckoutRequest;
import com.library.dto.LoanResponse;
import com.library.service.LendingService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/loans")
public class LoanController {

    private final LendingService lendingService;

    public LoanController(LendingService lendingService) {
        this.lendingService = lendingService;
    }

    @PostMapping("/checkout")
    @ResponseStatus(HttpStatus.CREATED)
    public LoanResponse checkout(@Valid @RequestBody CheckoutRequest request) {
        return lendingService.checkout(request);
    }

    @PostMapping("/{loanId}/return")
    public LoanResponse returnBook(@PathVariable Long loanId) {
        return lendingService.returnBook(loanId);
    }

    @GetMapping("/active")
    public List<LoanResponse> active() {
        return lendingService.activeLoans();
    }

    @GetMapping("/overdue")
    public List<LoanResponse> overdue() {
        return lendingService.overdueLoans();
    }
}
